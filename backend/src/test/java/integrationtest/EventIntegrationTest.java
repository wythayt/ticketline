package integrationtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.application.SeatMapService;
import ticketline.application.email.PurchaseEmailServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ticketline.BackendApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "fake-data.enabled=false"
})
class EventIntegrationTest {

    private static final String TEST_EMAIL = "event@example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    VenueLayoutRepository venueLayoutRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JournalRepository journalRepository;

    @MockBean
    private PurchaseEmailServiceImpl purchaseEmailService;

    @MockBean
    private SeatMapService seatMapService;

    @MockBean
    private InvoiceService invoiceService;

    @BeforeEach
    void seedUser() {
        userRepository.deleteAll();
        User user = new User();
        user.setFirstName("Event");
        user.setLastName("Tester");
        user.setEmail(TEST_EMAIL);
        user.setRole("CUSTOMER");
        user.setPasswordHash("hashhashhash");
        userRepository.save(user);

        InvoiceDTO invoiceDto = new InvoiceDTO(
            1L,
            "INV-1",
            1L,
            Instant.now(),
            0.0,
            0.0,
            "Customer",
            "Ticketline",
            List.<InvoiceItemDTO>of()
        );
        when(invoiceService.createInvoice(anyLong(), anyString(), anyList(), anyList(), anyInt()))
            .thenReturn(invoiceDto);
        when(invoiceService.getInvoicePdf(anyLong())).thenReturn(new byte[0]);
    }

    private Event createEvent(String title) {
        return createEvent(title, 5);
    }

    private Event createEvent(String title, int popularityScore) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription("Test event description");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(120);
        event.setOrganizationName("Test Org");
        event.setImage("/media/1.jpg");
        event.setPopularityScore(popularityScore);
        return eventRepository.save(event);
    }

    private Performance createPerformance(Event event, String city, String venue) {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        layout = venueLayoutRepository.save(layout);

        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setCity(city);
        performance.setVenue(venue);
        performance.setDate(LocalDate.now().plusDays(3));
        performance.setTime(LocalTime.of(19, 30));
        performance.setVenueLayout(layout);
        return performanceRepository.save(performance);
    }

    @Test
    void getAllEvents_andGetEventById_returnsSeededEvents() throws Exception {
        Event first = createEvent("Rock Night");
        createEvent("Jazz Evening");

        mvc.perform(get("/api/events"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[?(@.id==" + first.getEventId() + ")].title", contains("Rock Night")));

        mvc.perform(get("/api/events/event")
                .param("eventId", String.valueOf(first.getEventId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(first.getEventId()))
            .andExpect(jsonPath("$.title").value("Rock Night"))
            .andExpect(jsonPath("$.organizationName").value("Test Org"));
    }

    @Test
    void getPerformancesEndpoints_returnSeededPerformances() throws Exception {
        Event event = createEvent("Electro Fest");
        Performance first = createPerformance(event, "Vienna", "Arena");
        createPerformance(event, "Graz", "Open Air");

        mvc.perform(get("/api/events/allPerformances")
                .param("eventId", String.valueOf(event.getEventId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[?(@.performanceId==" + first.getPerformanceId() + ")].city", contains("Vienna")));

        mvc.perform(get("/api/events/performance")
                .param("performanceId", String.valueOf(first.getPerformanceId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performanceId").value(first.getPerformanceId()))
            .andExpect(jsonPath("$.city").value("Vienna"))
            .andExpect(jsonPath("$.venue").value("Arena"));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void top10Events_updatesAfterPurchaseAndCancel() throws Exception {
        Event targetEvent = createEvent("Top Concert", 1);
        for (int i = 0; i < 10; i++) {
            createEvent("Other Event " + i, 5);
        }

        Performance performance = createPerformance(targetEvent, "Vienna", "Arena");
        performance.setStandingAvailability(100);
        performance.setStandingPrice(25.0);
        performanceRepository.save(performance);

        mvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(performance.getPerformanceId()))
                .param("quantity", "10")
        ).andExpect(status().isOk());

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        mvc.perform(
                post("/api/checkout/{checkoutId}/pay", checkoutId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"receiptEmail":"event@example.com"}
                    """)
            )
            .andExpect(status().isOk());

        mvc.perform(get("/api/events/top10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(targetEvent.getEventId()));

        Long userId = userRepository.findByEmailIgnoreCase(TEST_EMAIL).orElseThrow().getId();
        List<TicketInfo> tickets = journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PURCHASED);
        long ticketId = tickets.getFirst().getId();

        mvc.perform(
            post("/api/journal/cancel")
                .param("ticketId", String.valueOf(ticketId))
        ).andExpect(status().isOk());

        mvc.perform(get("/api/events/top10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(10)))
            .andExpect(jsonPath("$[?(@.id==" + targetEvent.getEventId() + ")]", hasSize(0)));
    }
}
