package unittests.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.util.ReflectionTestUtils;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.api.mapper.InvoicePdfMapper;
import ticketline.application.invoice.InvoicePdfGeneratorService;
import ticketline.application.invoice.InvoiceServiceImpl;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.repository.CancellationInvoiceRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InvoiceServiceImpl.
 * Verifies invoice creation, lookup, reuse logic, and PDF generation.
 */
public class InvoiceServiceImplTest {

    private InvoiceRepository invoiceRepo;
    private InvoiceNumberGeneratorService numberGenerator;
    private InvoicePdfGeneratorService pdfGenerator;
    private InvoiceMapper invoiceMapper;
    private InvoicePdfMapper pdfMapper;

    private InvoiceServiceImpl service;

    private CancellationInvoiceRepository cancellationRepo;
    private CancellationInvoiceMapper cancellationMapper;
    private InvoiceNumberGeneratorService cancellationNumberGenerator;

    @BeforeEach
    void setup() {
        invoiceRepo = mock(InvoiceRepository.class);
        numberGenerator = mock(InvoiceNumberGeneratorService.class);

        pdfGenerator = mock(InvoicePdfGeneratorService.class);
        invoiceMapper = mock(InvoiceMapper.class);
        pdfMapper = mock(InvoicePdfMapper.class);

        cancellationRepo = mock(CancellationInvoiceRepository.class);
        cancellationMapper = mock(CancellationInvoiceMapper.class);

        service = new InvoiceServiceImpl(
            invoiceRepo,
            numberGenerator,
            pdfGenerator,
            invoiceMapper,
            pdfMapper,
            cancellationRepo,
            cancellationMapper
        );
    }



    @Test
    void createInvoice_createsNewInvoiceWhenNoneExists() {
        // Given
        long orderId = 10L;

        when(invoiceRepo.findFirstByOrderId(orderId)).thenReturn(Optional.empty());
        when(numberGenerator.generateInvoiceNumber()).thenReturn("INV-2025-000001");

        Invoice saved = new Invoice();
        saved.setOrderId(orderId);
        saved.setInvoiceNumber("INV-2025-000001");
        saved.setCreatedAt(Instant.now());

        when(invoiceRepo.save(any())).thenReturn(saved);

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceNumber = "INV-2025-000001";

        when(invoiceMapper.toDto(saved)).thenReturn(dto);

        // When
        InvoiceDTO result = service.createInvoice(orderId, "Customer A");

        // Then
        assertEquals("INV-2025-000001", result.invoiceNumber);
        verify(numberGenerator).generateInvoiceNumber();
        verify(invoiceRepo).save(any(Invoice.class));
    }

    @Test
    void createInvoice_reusesExistingInvoice() {
        long orderId = 10L;

        Invoice existing = new Invoice();
        existing.setInvoiceNumber("INV-2025-000005");

        when(invoiceRepo.findFirstByOrderId(orderId)).thenReturn(Optional.of(existing));

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceNumber = "INV-2025-000005";

        when(invoiceMapper.toDto(existing)).thenReturn(dto);

        // When
        InvoiceDTO result = service.createInvoice(orderId, "Customer A");

        // Then
        assertEquals("INV-2025-000005", result.invoiceNumber);
        verify(numberGenerator, never()).generateInvoiceNumber();
        verify(invoiceRepo, never()).save(any());
    }

    @Test
    void getInvoicePdf_generatesPdf() {
        long invoiceId = 99L;

        Invoice invoice = new Invoice();
        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        InvoicePdfData data = new InvoicePdfData();
        when(pdfMapper.toPdfData(invoice)).thenReturn(data);

        byte[] pdfBytes = new byte[]{1,2,3};
        when(pdfGenerator.generateInvoicePdf(data)).thenReturn(pdfBytes);

        // When
        byte[] result = service.getInvoicePdf(invoiceId);

        // Then
        assertArrayEquals(pdfBytes, result);
        verify(pdfGenerator).generateInvoicePdf(data);
    }

    @Test
    void getInvoicesByOrderId_mapsInvoicesCorrectly() {
        long orderId = 7L;

        Invoice inv1 = new Invoice();
        Invoice inv2 = new Invoice();
        when(invoiceRepo.findAllByOrderId(orderId)).thenReturn(List.of(inv1, inv2));

        InvoiceDTO dto1 = new InvoiceDTO();
        InvoiceDTO dto2 = new InvoiceDTO();

        when(invoiceMapper.toDto(inv1)).thenReturn(dto1);
        when(invoiceMapper.toDto(inv2)).thenReturn(dto2);

        // When
        List<InvoiceDTO> result = service.getInvoicesByOrderId(orderId);

        // Then
        assertEquals(2, result.size());
        verify(invoiceMapper).toDto(inv1);
        verify(invoiceMapper).toDto(inv2);
    }
    @Test
    void getInvoice_returnsMappedDto() {
        long invoiceId = 1L;

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-2025-000010");

        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceNumber = "INV-2025-000010";

        when(invoiceMapper.toDto(invoice)).thenReturn(dto);

        // When
        InvoiceDTO result = service.getInvoice(invoiceId);

        // Then
        assertEquals("INV-2025-000010", result.invoiceNumber);
        verify(invoiceMapper).toDto(invoice);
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

        CancellationInvoiceDTO dto = new CancellationInvoiceDTO();
        dto.cancellationInvoiceNumber = "CIN-2025-000001";

        when(cancellationMapper.toDto(any())).thenReturn(dto);

        CancellationInvoiceDTO result = service.createCancellationInvoice(invoiceId);

        assertEquals("CIN-2025-000001", result.cancellationInvoiceNumber);
        verify(cancellationRepo).save(any());
    }

    @Test
    void getCancellationPdf_generatesPdfCorrectly() {
        long id = 90L;

        CancellationInvoice ci = new CancellationInvoice();
        when(cancellationRepo.findById(id)).thenReturn(Optional.of(ci));

        InvoicePdfData data = new InvoicePdfData();
        when(pdfMapper.toCancellationPdfData(ci)).thenReturn(data);

        byte[] pdf = new byte[]{9,9,9};
        when(pdfGenerator.generateCancellationInvoicePdf(data)).thenReturn(pdf);

        byte[] result = service.getCancellationInvoicePdf(id);

        assertArrayEquals(pdf, result);
        verify(pdfGenerator).generateCancellationInvoicePdf(data);
    }
}
