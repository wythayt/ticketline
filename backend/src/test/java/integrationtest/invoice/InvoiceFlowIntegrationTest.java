package integrationtest.invoice;

import com.jayway.jsonpath.JsonPath;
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
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.User;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.InvoiceRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.datagenerator.FakeEventAndPerformanceLoader;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.infrastructure.storage.DocumentStorage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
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

    @MockBean private FakeEventAndPerformanceLoader fakeEventAndPerformanceLoader;
    @MockBean private PerformanceRepository performanceRepository;
    @MockBean private InvoicePdfGeneratorService pdfGenerator;
    @MockBean private InvoiceNumberGeneratorService invoiceNumberGenerator;
    @MockBean private DocumentStorage documentStorage;


    private User owner;
    private User other;
    private CheckoutSession session;

    @BeforeEach
    void setup() {
        owner = new User();
        owner.setEmail("owner@test.com");
        owner.setFirstName("Owner");
        owner.setLastName("Customer");
        owner.setPasswordHash("12345678");
        owner = userRepository.save(owner);

        other = new User();
        other.setEmail("other@test.com");
        other.setFirstName("Other");
        other.setLastName("Customer");
        other.setPasswordHash("12345678");
        other = userRepository.save(other);

        session = new CheckoutSession(
            owner,
            LocalDateTime.now().minusMinutes(1),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            55.0,
            CheckoutType.CARTCHECKOUT
        );
        session = checkoutSessionRepository.save(session);

        when(invoiceNumberGenerator.generateInvoiceNumber()).thenReturn("INV-TEST-0001");
        when(invoiceNumberGenerator.generateCancellationInvoiceNumber()).thenReturn("CINV-TEST-0001");

        Performance perf = org.mockito.Mockito.mock(Performance.class);
        ticketline.domain.model.Event event = org.mockito.Mockito.mock(ticketline.domain.model.Event.class);

        when(event.getTitle()).thenReturn("Rock Night");
        when(perf.getEvent()).thenReturn(event);
        when(perf.getDate()).thenReturn(LocalDate.of(2026, 1, 10));
        when(perf.getTime()).thenReturn(LocalTime.of(19, 30));
        when(perf.getVenue()).thenReturn("Stadthalle");
        when(perf.getCity()).thenReturn("Vienna");

        when(performanceRepository.findByPerformanceId(77L)).thenReturn(perf);

        when(pdfGenerator.generateInvoicePdf(any(InvoicePdfData.class)))
            .thenReturn(new byte[]{1, 2, 3, 4});

        when(pdfGenerator.generateCancellationInvoicePdf(any(InvoicePdfData.class)))
            .thenReturn(new byte[]{9, 9, 9});
    }

    @Test
    void fullFlow_ownerCanAccessAndOtherCannot() throws Exception {
        Ticket t = new Ticket();
        t.setPerformanceId(77L);
        t.setEventId(555L);
        t.setVenueType(VenueType.SEATED);
        t.setRowNumber(3);
        t.setSeatNumber(10);
        t.setPrice(55.0);
        t.setUserId(owner.getId());
        t.setOrderId(session.getId());

        var createdDto = invoiceService.createInvoice(session.getId(), "Owner Customer", List.of(t));
        assertEquals("INV-TEST-0001", createdDto.invoiceNumber());

        Invoice savedInvoice = invoiceRepository.findFirstByOrderId(session.getId())
            .orElseThrow();
        Long invoiceId = savedInvoice.getInvoiceId();

        mockMvc.perform(get("/api/invoice/{id}", invoiceId).with(user("owner@test.com")))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/invoice/{id}", invoiceId).with(user("other@test.com")))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/invoice/{id}/pdf", invoiceId).with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(content().bytes(new byte[]{1, 2, 3, 4}));

        String cancelBody = mockMvc.perform(
                post("/api/invoice/{id}/cancel", invoiceId).with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Number cancellationIdNum = JsonPath.read(cancelBody, "$.cancellationInvoiceId");
        Long cancellationId = cancellationIdNum.longValue();

        mockMvc.perform(get("/api/invoice/cancellation/{id}/pdf", cancellationId)
                .with(user("owner@test.com")))
            .andExpect(status().isOk())
            .andExpect(header().string(
                HttpHeaders.CONTENT_DISPOSITION,
                containsString("cancellation-invoice-" + cancellationId)))
            .andExpect(content().bytes(new byte[]{9, 9, 9}));

        mockMvc.perform(get("/api/invoice/cancellation/{id}/pdf", cancellationId)
                .with(user("other@test.com")))
            .andExpect(status().isForbidden());
    }
}
