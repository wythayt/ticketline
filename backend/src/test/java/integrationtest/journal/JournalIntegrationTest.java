package integrationtest.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.application.JournalService;
import ticketline.application.SeatMapService;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.CartItem;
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

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = BackendApplication.class)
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
class JournalIntegrationTest {

    private static final String TEST_EMAIL = "journal@example.com";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JournalService journalService;

    @Autowired
    JournalRepository journalRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    VenueLayoutRepository venueLayoutRepository;

    @MockBean
    SeatMapService seatMapService;

    @MockBean
    InvoiceService invoiceService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setFirstName("Journal");
        user.setLastName("Tester");
        user.setEmail(TEST_EMAIL);
        user.setRole("CUSTOMER");
        user.setPasswordHash("hashhashhash");
        user = userRepository.save(user);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void cancelTicket_whenPerformanceIn12Hours_fails() throws Exception {
        Performance performance = createPerformance(LocalDateTime.now().plusHours(12));
        long ticketId = purchaseTicketForPerformance(performance);

        mockMvc.perform(
                post("/api/journal/cancel")
                    .param("ticketId", String.valueOf(ticketId))
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error", is("Cancellation is only allowed more than 24 hours before performance")));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void cancelTicket_whenPerformanceInTwoDays_succeeds() throws Exception {
        Performance performance = createPerformance(LocalDateTime.now().plusDays(2));
        long ticketId = purchaseTicketForPerformance(performance);

        mockMvc.perform(
                post("/api/journal/cancel")
                    .param("ticketId", String.valueOf(ticketId))
            )
            .andExpect(status().isOk());

        TicketInfo ticketInfo = journalRepository.findTicketInfoById(ticketId);
        assertEquals(JournalItemType.CANCELED, ticketInfo.getType());
    }

    private Performance createPerformance(LocalDateTime dateTime) {
        Event event = new Event();
        event.setTitle("Test Event");
        event.setDescription("desc");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(90);
        event.setOrganizationName("Org");
        event.setImage("/media/1.jpg");
        event.setPopularityScore(5);
        event = eventRepository.save(event);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        layout = venueLayoutRepository.save(layout);

        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setVenueLayout(layout);
        performance.setCity("Vienna");
        performance.setVenue("Arena");
        performance.setDate(dateTime.toLocalDate());
        performance.setTime(LocalTime.of(dateTime.getHour(), dateTime.getMinute()));

        return performanceRepository.save(performance);
    }

    private long purchaseTicketForPerformance(Performance performance) {
        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setQuantity(1);

        journalService.addPurchasedTicketToJournal(user.getId(), cartItem, 0L);

        Pageable pageable = PageRequest.of(0, 10);
        Page<TicketInfo> page = journalRepository.findAllByUser_IdAndType(
            user.getId(),
            JournalItemType.PURCHASED,
            pageable
        );

        assertFalse(page.isEmpty());
        return page.getContent().get(0).getId();
    }
}
