/*package integrationtest.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.BackendApplication;
import ticketline.application.invoice.InvoicePdfGeneratorService;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.User;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.datagenerator.FakeEventAndPerformanceLoader;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.domain.model.CheckoutSession;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for end-to-end invoice flow:
 * user -> checkoutSession(order) -> createInvoice -> access DTO/PDF -> cancellation -> cancellation PDF.
 *
 * Notes:
 * - Uses real repositories (H2/in-memory in test profile).
 * - Mocks PDF generator + invoice number generator + performance repository.
 * - Uses MockMvc + spring-security-test to simulate authenticated requests.
 */
/*@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",

    "security.jwt.secret=a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "security.jwt.issuer=ticketline",
    "security.jwt.audience=test",
    "security.jwt.expiration-time=900000",


    "stripe.secret-key=sk_test_dummy"
})
public class InvoiceFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private InvoiceService invoiceService;

    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private CheckoutSessionRepository checkoutSessionRepository;
    @Autowired private UserRepository userRepository;

    @MockBean
    private FakeEventAndPerformanceLoader fakeEventAndPerformanceLoader;
    @MockBean private PerformanceRepository performanceRepository;
    @MockBean private InvoicePdfGeneratorService pdfGenerator;
    @MockBean private InvoiceNumberGeneratorService invoiceNumberGenerator;

    private User owner;
    private User other;
    private CheckoutSession session;

    @BeforeEach
    void setup() {
        // --- create users ---
        owner = new User();
        // IMPORTANT: adapt setters/fields to your User entity
        owner.setEmail("owner@test.com");
        owner.setPasswordHash("x"); // if required by constraints
        owner = userRepository.save(owner);

        other = new User();
        other.setEmail("other@test.com");
        other.setPasswordHash("x");
        other = userRepository.save(other);

        // --- create checkout session (this is your "order") ---
        session = new CheckoutSession(
            owner,
            LocalDateTime.now().minusMinutes(1),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            55.0
        );
        session = checkoutSessionRepository.save(session);

        // --- mock invoice numbering ---
        when(invoiceNumberGenerator.generateInvoiceNumber()).thenReturn("INV-TEST-0001");
        when(invoiceNumberGenerator.generateCancellationInvoiceNumber()).thenReturn("CINV-TEST-0001");

        // --- mock performance lookup used by createInvoice ---
        Performance perf = org.mockito.Mockito.mock(Performance.class);
        ticketline.domain.model.Event event = org.mockito.Mockito.mock(ticketline.domain.model.Event.class);

        when(event.getTitle()).thenReturn("Rock Night");
        when(perf.getEvent()).thenReturn(event);
        when(perf.getDate()).thenReturn(LocalDate.of(2026, 1, 10));
        when(perf.getTime()).thenReturn(LocalTime.of(19, 30));
        when(perf.getVenue()).thenReturn("Stadthalle");
        when(perf.getCity()).thenReturn("Vienna");

        when(performanceRepository.findByPerformanceId(77L)).thenReturn(perf);

        // --- mock pdf generator to return deterministic bytes ---
        when(pdfGenerator.generateInvoicePdf(any(InvoicePdfData.class)))
            .thenReturn(new byte[]{1, 2, 3, 4});

        when(pdfGenerator.generateCancellationInvoicePdf(any(InvoicePdfData.class)))
            .thenReturn(new byte[]{9, 9, 9});
    }

    @Test
    void fullFlow_ownerCanAccessAndOtherCannot() throws Exception {
        // --- create invoice (called after successful payment in real flow) ---
        Ticket t = new Ticket();
        t.setPerformanceId(77L);
        t.setEventId(555L);
        t.setVenueType(VenueType.SEATED);
        t.setRowNumber(3);
        t.setSeatNumber(10);
        t.setPrice(55.0);

        // Important for your domain consistency (even if service doesn't use them now)
        t.setUserId(owner.getId());
        t.setOrderId(session.getId());

        var createdDto = invoiceService.createInvoice(session.getId(), "Owner Customer", List.of(t));
        assertNotNull(createdDto);
        assertEquals("INV-TEST-0001", createdDto.invoiceNumber);

        // fetch invoiceId from DB to use endpoints
        Invoice savedInvoice = invoiceRepository.findFirstByOrderId(session.getId())
            .orElseThrow(() -> new AssertionError("Invoice not saved"));
        Long invoiceId = savedInvoice.getInvoiceId();
        assertNotNull(invoiceId);

        // --- owner: GET invoice DTO ---
        mockMvc.perform(get("/api/invoice/{invoiceId}", invoiceId)
                .with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.invoiceNumber").value("INV-TEST-0001"));

        // --- other user: forbidden ---
        mockMvc.perform(get("/api/invoice/{invoiceId}", invoiceId)
                .with(user("other@test.com")))
            .andExpect(status().isForbidden());

        // --- owner: GET invoice PDF ---
        mockMvc.perform(get("/api/invoice/{invoiceId}/pdf", invoiceId)
                .with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("invoice-" + invoiceId)))
            .andExpect(content().bytes(new byte[]{1, 2, 3, 4}));

        // --- owner: create cancellation invoice ---
        String cancelJson = mockMvc.perform(post("/api/invoice/{invoiceId}/cancel", invoiceId)
                .with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.cancellationInvoiceNumber").value("CINV-TEST-0001"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        // We need cancellation id to request /cancellation/{id}/pdf
        // If your CancellationInvoiceDTO has "id" field -> use it.
        // If not, simplest is to parse from DB; below is "DB-safe" approach:

        var cancellation = invoiceService.createCancellationInvoiceForUser(invoiceId, "owner@test.com");
        Long cancellationId = cancellation.cancellationInvoiceId; // <-- adapt if your DTO uses different field name
        assertNotNull(cancellationId);

        // --- owner: GET cancellation PDF ---
        mockMvc.perform(get("/api/invoice/cancellation/{id}/pdf", cancellationId)
                .with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("cancellation-invoice-" + cancellationId)))
            .andExpect(content().bytes(new byte[]{9, 9, 9}));

        // --- other user: forbidden cancellation pdf ---
        mockMvc.perform(get("/api/invoice/cancellation/{id}/pdf", cancellationId)
                .with(user("other@test.com")))
            .andExpect(status().isForbidden());
    }
}
*/