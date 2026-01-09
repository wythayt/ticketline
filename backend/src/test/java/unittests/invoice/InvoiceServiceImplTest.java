package unittests.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;
import ticketline.application.invoice.InvoicePdfGeneratorService;
import ticketline.application.invoice.InvoiceServiceImpl;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.User;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;
import ticketline.domain.repository.CancellationInvoiceRepository;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.infrastructure.storage.DocumentStorage;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InvoiceServiceImpl.
 * Verifies invoice creation, lookup, reuse logic, PDF generation and access control.
 */
class InvoiceServiceImplTest {

    private InvoiceRepository invoiceRepo;
    private CancellationInvoiceRepository cancellationRepo;
    private PerformanceRepository performanceRepo;
    private CheckoutSessionRepository checkoutRepo;
    private UserRepository userRepo;

    private InvoiceNumberGeneratorService numberGenerator;
    private InvoicePdfGeneratorService pdfGenerator;

    private InvoiceMapper invoiceMapper;
    private InvoicePdfMapper pdfMapper;
    private CancellationInvoiceMapper cancellationMapper;

    private DocumentStorage documentStorage;

    private InvoiceServiceImpl service;

    @BeforeEach
    void setup() {
        invoiceRepo = mock(InvoiceRepository.class);
        cancellationRepo = mock(CancellationInvoiceRepository.class);
        performanceRepo = mock(PerformanceRepository.class);
        checkoutRepo = mock(CheckoutSessionRepository.class);
        userRepo = mock(UserRepository.class);

        numberGenerator = mock(InvoiceNumberGeneratorService.class);
        pdfGenerator = mock(InvoicePdfGeneratorService.class);

        invoiceMapper = mock(InvoiceMapper.class);
        pdfMapper = mock(InvoicePdfMapper.class);
        cancellationMapper = mock(CancellationInvoiceMapper.class);

        documentStorage = mock(DocumentStorage.class);

        service = new InvoiceServiceImpl(
            invoiceRepo,
            numberGenerator,
            pdfGenerator,
            invoiceMapper,
            pdfMapper,
            cancellationRepo,
            cancellationMapper,
            performanceRepo,
            checkoutRepo,
            userRepo,
            documentStorage
        );
    }

    @Test
    void createInvoice_createsNewInvoiceWhenNoneExists() {
        long orderId = 10L;

        Ticket t = new Ticket();
        t.setPerformanceId(77L);
        t.setEventId(555L);
        t.setVenueType(VenueType.SEATED);
        t.setRowNumber(3);
        t.setSeatNumber(10);
        t.setPrice(55.0);

        Performance perf = mock(Performance.class);
        var event = mock(ticketline.domain.model.Event.class);

        when(event.getTitle()).thenReturn("Rock Night");
        when(perf.getEvent()).thenReturn(event);
        when(perf.getDate()).thenReturn(LocalDate.of(2026, 1, 10));
        when(perf.getTime()).thenReturn(LocalTime.of(19, 30));
        when(perf.getVenue()).thenReturn("Stadthalle");
        when(perf.getCity()).thenReturn("Vienna");

        when(invoiceRepo.findFirstByOrderId(orderId)).thenReturn(Optional.empty());
        when(numberGenerator.generateInvoiceNumber()).thenReturn("INV-2025-000001");
        when(performanceRepo.findByPerformanceId(77L)).thenReturn(perf);

        Invoice saved = new Invoice();
        saved.setOrderId(orderId);
        saved.setInvoiceNumber("INV-2025-000001");
        saved.setCreatedAt(Instant.now());
        saved.setItems(List.of(new InvoiceItem()));

        when(invoiceRepo.save(any(Invoice.class))).thenReturn(saved);

        InvoiceDTO dto = new InvoiceDTO(
            1L,
            "INV-2025-000001",
            orderId,
            saved.getCreatedAt(),
            0.0,
            0.0,
            null,
            null,
            List.of()
        );

        when(invoiceMapper.toDto(saved)).thenReturn(dto);

        InvoiceDTO result = service.createInvoice(orderId, "Customer A", List.of(t));

        assertEquals("INV-2025-000001", result.invoiceNumber());

        verify(invoiceRepo).findFirstByOrderId(orderId);
        verify(numberGenerator).generateInvoiceNumber();
        verify(performanceRepo).findByPerformanceId(77L);
        verify(invoiceRepo).save(any(Invoice.class));
        verify(invoiceMapper).toDto(saved);
    }

    @Test
    void createInvoice_reusesExistingInvoice() {
        long orderId = 10L;

        Invoice existing = new Invoice();
        existing.setInvoiceNumber("INV-2025-000005");

        when(invoiceRepo.findFirstByOrderId(orderId)).thenReturn(Optional.of(existing));

        InvoiceDTO dto = new InvoiceDTO(
            null,
            "INV-2025-000005",
            null,
            null,
            0.0,
            0.0,
            null,
            null,
            List.of()
        );

        when(invoiceMapper.toDto(existing)).thenReturn(dto);

        Ticket dummy = new Ticket();
        dummy.setPerformanceId(1L);
        dummy.setEventId(1L);
        dummy.setVenueType(VenueType.STANDING);
        dummy.setPrice(10.0);

        InvoiceDTO result = service.createInvoice(orderId, "Customer A", List.of(dummy));

        assertEquals("INV-2025-000005", result.invoiceNumber());

        verify(invoiceRepo).findFirstByOrderId(orderId);
        verify(numberGenerator, never()).generateInvoiceNumber();
        verify(performanceRepo, never()).findByPerformanceId(anyLong());
        verify(invoiceRepo, never()).save(any());
    }

    @Test
    void createInvoice_throwsIfTicketsEmpty() {
        long orderId = 10L;
        when(invoiceRepo.findFirstByOrderId(orderId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
            service.createInvoice(orderId, "Customer A", List.of())
        );

        verify(invoiceRepo).findFirstByOrderId(orderId);
        verify(invoiceRepo, never()).save(any());
    }

    @Test
    void getInvoice_returnsMappedDto() {
        long invoiceId = 1L;

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-2025-000010");

        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        InvoiceDTO dto = new InvoiceDTO(
            null,
            "INV-2025-000010",
            null,
            null,
            0.0,
            0.0,
            null,
            null,
            List.of()
        );

        when(invoiceMapper.toDto(invoice)).thenReturn(dto);

        InvoiceDTO result = service.getInvoice(invoiceId);

        assertEquals("INV-2025-000010", result.invoiceNumber());
        verify(invoiceMapper).toDto(invoice);
    }

    @Test
    void getInvoicesByOrderId_mapsInvoicesCorrectly() {
        long orderId = 7L;

        Invoice inv1 = new Invoice();
        Invoice inv2 = new Invoice();

        when(invoiceRepo.findAllByOrderId(orderId)).thenReturn(List.of(inv1, inv2));

        InvoiceDTO dto1 = new InvoiceDTO(null, null, null, null, 0.0, 0.0, null, null, List.of());
        InvoiceDTO dto2 = new InvoiceDTO(null, null, null, null, 0.0, 0.0, null, null, List.of());

        when(invoiceMapper.toDto(inv1)).thenReturn(dto1);
        when(invoiceMapper.toDto(inv2)).thenReturn(dto2);

        List<InvoiceDTO> result = service.getInvoicesByOrderId(orderId);

        assertEquals(2, result.size());
        verify(invoiceMapper).toDto(inv1);
        verify(invoiceMapper).toDto(inv2);
    }

    @Test
    void getInvoicePdf_generatesPdfAndStoresItWhenNoPdfPath() {
        long invoiceId = 99L;

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-TEST-001");
        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        InvoicePdfData data = new InvoicePdfData();
        when(pdfMapper.toPdfData(invoice)).thenReturn(data);

        byte[] pdfBytes = new byte[]{1, 2, 3};
        when(pdfGenerator.generateInvoicePdf(data)).thenReturn(pdfBytes);


        when(documentStorage.saveInvoicePdf(anyString(), any())).thenReturn("invoices/INV-TEST-001.pdf");

        byte[] result = service.getInvoicePdf(invoiceId);

        assertArrayEquals(pdfBytes, result);
        verify(pdfGenerator).generateInvoicePdf(data);
        verify(documentStorage).saveInvoicePdf(eq("INV-TEST-001"), eq(pdfBytes));
    }


    // Ownership tests
    @Test
    void getInvoiceForUser_allowsRightfulOwner() {
        long invoiceId = 5L;
        long orderId = 10L;
        String subject = "user@mail.com";

        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        User user = mock(User.class);
        when(user.getId()).thenReturn(42L);
        when(userRepo.findByEmail(subject)).thenReturn(user);

        User sessionUser = mock(User.class);
        when(sessionUser.getId()).thenReturn(42L);

        CheckoutSession session = mock(CheckoutSession.class);
        when(session.getUser()).thenReturn(sessionUser);
        when(checkoutRepo.findCheckoutSessionById(orderId)).thenReturn(session);

        InvoiceDTO dto = new InvoiceDTO(
            invoiceId,
            null,
            null,
            null,
            0.0,
            0.0,
            null,
            null,
            List.of()
        );

        when(invoiceMapper.toDto(invoice)).thenReturn(dto);

        InvoiceDTO result = service.getInvoiceForUser(invoiceId, subject);

        assertEquals(invoiceId, result.invoiceId());
        verify(invoiceMapper).toDto(invoice);
    }

    @Test
    void getInvoiceForUser_deniesIfNotOwner() {
        long invoiceId = 5L;
        long orderId = 10L;
        String subject = "user@mail.com";

        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(userRepo.findByEmail(subject)).thenReturn(user);

        User sessionUser = mock(User.class);
        when(sessionUser.getId()).thenReturn(999L);

        CheckoutSession session = mock(CheckoutSession.class);
        when(session.getUser()).thenReturn(sessionUser);
        when(checkoutRepo.findCheckoutSessionById(orderId)).thenReturn(session);

        assertThrows(AccessDeniedException.class, () ->
            service.getInvoiceForUser(invoiceId, subject)
        );
    }

    @Test
    void getInvoicePdfForUser_generatesPdfIfOwner() {
        long invoiceId = 7L;
        long orderId = 11L;
        String subject = "user@mail.com";

        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        invoice.setInvoiceNumber("INV-USER-001");
        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        User user = mock(User.class);
        when(user.getId()).thenReturn(123L);
        when(userRepo.findByEmail(subject)).thenReturn(user);

        User sessionUser = mock(User.class);
        when(sessionUser.getId()).thenReturn(123L);

        CheckoutSession session = mock(CheckoutSession.class);
        when(session.getUser()).thenReturn(sessionUser);
        when(checkoutRepo.findCheckoutSessionById(orderId)).thenReturn(session);

        InvoicePdfData data = new InvoicePdfData();
        when(pdfMapper.toPdfData(invoice)).thenReturn(data);

        byte[] pdfBytes = new byte[]{4, 5, 6};
        when(pdfGenerator.generateInvoicePdf(data)).thenReturn(pdfBytes);
        when(documentStorage.saveInvoicePdf(anyString(), any())).thenReturn("invoices/INV-USER-001.pdf");

        byte[] result = service.getInvoicePdfForUser(invoiceId, subject);

        assertArrayEquals(pdfBytes, result);
        verify(pdfGenerator).generateInvoicePdf(data);
    }

    @Test
    void createCancellationInvoiceForUser_deniesIfNotOwner() {
        long invoiceId = 50L;
        long orderId = 77L;
        String subject = "user@mail.com";

        Invoice original = new Invoice();
        original.setInvoiceNumber("INV-2025-000050");
        original.setItems(List.of());
        original.setOrderId(orderId);
        ReflectionTestUtils.setField(original, "invoiceId", invoiceId);

        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(original));

        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(userRepo.findByEmail(subject)).thenReturn(user);

        User sessionUser = mock(User.class);
        when(sessionUser.getId()).thenReturn(2L);

        CheckoutSession session = mock(CheckoutSession.class);
        when(session.getUser()).thenReturn(sessionUser);
        when(checkoutRepo.findCheckoutSessionById(orderId)).thenReturn(session);

        assertThrows(AccessDeniedException.class, () ->
            service.createCancellationInvoiceForUser(invoiceId, subject)
        );
    }

    @Test
    void createCancellationInvoice_createsNewCancellationInvoice() {
        long invoiceId = 50L;

        Invoice original = new Invoice();
        original.setInvoiceNumber("INV-2025-000050");
        original.setCustomerInfo("John");
        original.setSellerInfo("TicketLine");
        original.setItems(List.of());

        ReflectionTestUtils.setField(original, "invoiceId", invoiceId);

        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(original));
        when(cancellationRepo.findFirstByOriginalInvoiceId(invoiceId)).thenReturn(Optional.empty());

        when(numberGenerator.generateCancellationInvoiceNumber())
            .thenReturn("CIN-2025-000001");

        CancellationInvoiceDTO dto = new CancellationInvoiceDTO(
            null,
            "CIN-2025-000001",
            null,
            null,
            Instant.now(),
            0.0,
            0.0,
            null,
            null,
            List.of()
        );

        when(cancellationMapper.toDto(any())).thenReturn(dto);

        CancellationInvoiceDTO result = service.createCancellationInvoice(invoiceId);

        assertEquals("CIN-2025-000001", result.cancellationInvoiceNumber());
        verify(cancellationRepo).save(any());
    }

    @Test
    void getCancellationPdf_generatesPdfCorrectlyAndStoresIt() {
        long id = 90L;

        CancellationInvoice ci = new CancellationInvoice();
        ci.setCancellationInvoiceNumber("CIN-2025-000090");
        when(cancellationRepo.findById(id)).thenReturn(Optional.of(ci));

        InvoicePdfData data = new InvoicePdfData();
        when(pdfMapper.toCancellationPdfData(ci)).thenReturn(data);

        byte[] pdf = new byte[]{9, 9, 9};
        when(pdfGenerator.generateCancellationInvoicePdf(data)).thenReturn(pdf);
        when(documentStorage.saveCancellationInvoicePdf(anyString(), any()))
            .thenReturn("cancellations/CIN-2025-000090.pdf");

        byte[] result = service.getCancellationInvoicePdf(id);

        assertArrayEquals(pdf, result);
        verify(pdfGenerator).generateCancellationInvoicePdf(data);
        verify(documentStorage).saveCancellationInvoicePdf(eq("CIN-2025-000090"), eq(pdf));
    }
}
