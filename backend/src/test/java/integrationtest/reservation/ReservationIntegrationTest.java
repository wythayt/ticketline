package integrationtest.reservation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ticketline.BackendApplication;
import ticketline.api.dto.JournalTicketDto;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class ReservationIntegrationTest {

    private static final String TEST_EMAIL = "reservation@example.com";

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired EventRepository eventRepository;
    @Autowired PerformanceRepository performanceRepository;
    @Autowired VenueLayoutRepository venueLayoutRepository;

    @BeforeEach
    void seedUser() {
        userRepository.deleteAll();
        User user = new User();
        user.setFirstName("Reservation");
        user.setLastName("Tester");
        user.setEmail(TEST_EMAIL);
        user.setPasswordHash("hashhashhash");
        user.setRole("CUSTOMER");
        userRepository.save(user);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void reserveTickets_createsReservation_andListsInJournal() throws Exception {
        Performance performance = createStandingPerformance();

        mockMvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(performance.getPerformanceId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        mockMvc.perform(post("/api/cart/reserveTickets"))
            .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/journal/reservations")
                    .param("page", "0")
                    .param("size", "10")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void reservationExpiration_returnsExpectedTime() throws Exception {
        Performance performance = createStandingPerformance();

        mockMvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(performance.getPerformanceId()))
                .param("quantity", "1")
        ).andExpect(status().isOk());

        mockMvc.perform(post("/api/cart/reserveTickets"))
            .andExpect(status().isOk());

        long ticketId = fetchReservedTicketId();

        MvcResult expirationResult = mockMvc.perform(
            get("/api/journal/reservationExpiration")
                .param("ticketId", String.valueOf(ticketId))
        ).andExpect(status().isOk()).andReturn();

        LocalDateTime expected = LocalDateTime.of(performance.getDate(), performance.getTime()).minusHours(24);
        LocalDateTime actual = LocalDateTime.parse(expirationResult.getResponse().getContentAsString().replace("\"", ""));
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void buyReserved_createsCheckoutSession_andCheckoutStatusIsOpen() throws Exception {
        Performance performance = createStandingPerformance();

        mockMvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(performance.getPerformanceId()))
                .param("quantity", "1")
        ).andExpect(status().isOk());

        mockMvc.perform(post("/api/cart/reserveTickets"))
            .andExpect(status().isOk());

        long ticketId = fetchReservedTicketId();

        MvcResult buyResult = mockMvc.perform(
            post("/api/journal/buyReserved")
                .param("ticketId", String.valueOf(ticketId))
        ).andExpect(status().isOk()).andReturn();

        String checkoutId = buyResult.getResponse().getContentAsString();

        mockMvc.perform(get("/api/checkout/" + checkoutId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void releaseReservation_removesFromJournal() throws Exception {
        Performance performance = createStandingPerformance();

        mockMvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(performance.getPerformanceId()))
                .param("quantity", "1")
        ).andExpect(status().isOk());

        mockMvc.perform(post("/api/cart/reserveTickets"))
            .andExpect(status().isOk());

        long ticketId = fetchReservedTicketId();

        mockMvc.perform(
            post("/api/journal/release")
                .param("ticketId", String.valueOf(ticketId))
        ).andExpect(status().isOk());

        mockMvc.perform(
                get("/api/journal/reservations")
                    .param("page", "0")
                    .param("size", "10")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0));
    }

    private long fetchReservedTicketId() throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/journal/reservations")
                    .param("page", "0")
                    .param("size", "10")
            )
            .andExpect(status().isOk())
            .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        JsonNode content = root.get("content");

        List<JournalTicketDto> tickets = objectMapper.convertValue(
            content,
            new TypeReference<List<JournalTicketDto>>() {}
        );

        assertThat(tickets).isNotEmpty();
        return tickets.getFirst().id();
    }

    private Performance createStandingPerformance() {
        Event event = new Event();
        event.setTitle("Reservation Event");
        event.setDescription("desc");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(120);
        event.setOrganizationName("Org");
        event.setImage("/media/1.jpg");
        event.setPopularityScore(5);
        event = eventRepository.save(event);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        layout = venueLayoutRepository.save(layout);

        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setCity("Vienna");
        performance.setVenue("Arena");
        performance.setDate(LocalDate.now().plusDays(5));
        performance.setTime(LocalTime.of(20, 0));
        performance.setVenueLayout(layout);
        performance.setStandingAvailability(100);
        performance.setStandingPrice(25.0);
        return performanceRepository.save(performance);
    }
}
