package integrationtest.seatmap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ticketline.BackendApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
class CartIntegrationTest {

    @Autowired MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    EventRepository eventRepository;
    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    VenueLayoutRepository venueLayoutRepository;
    @Autowired
    VenueSeatRepository venueSeatRepository;
    @Autowired
    VenueSectorRepository venueSectorRepository;

    @Autowired
    SeatmapSeatJpaRepository performanceSeatRepository;
    @Autowired
    SeatmapSectorJpaRepository performanceSectorRepository;

    private static final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void seedUser() {
        // UserRepository has both Optional and non-optional methods; endpoint uses findByEmail(String)
        // We insert the user so resolveUserId(authentication) works.
        if (userRepository.findByEmail(TEST_EMAIL) == null) {
            User u = new User();
            u.setFirstName("Test");
            u.setLastName("User");
            u.setEmail(TEST_EMAIL);
            u.setPasswordHash("hashhashhash"); // doesn't matter for WithMockUser
            u.setRole("CUSTOMER");
            userRepository.save(u);
        }
    }

    //Helpers
    private Event createEvent(String title) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription("desc");
        e.setCategory(EventCategory.CONCERT); // adjust if enum differs
        e.setDuration(120);
        e.setOrganizationName("Org");
        e.setImage("/media/1.jpg");
        e.setPopularityScore(5);
        return eventRepository.save(e);
    }

    private Performance createPerformance(Event event, VenueType type) {
        VenueLayout layout = new VenueLayout();
        layout.setType(type);
        layout = venueLayoutRepository.save(layout);

        Performance p = new Performance();
        p.setEvent(event);
        p.setCity("London");
        p.setVenue("Wembley Stadium");
        p.setDate(LocalDate.now().plusDays(10));
        p.setTime(LocalTime.of(19, 0));
        p.setVenueLayout(layout);

        return performanceRepository.save(p);
    }

    //Tests

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void standing_addToCart_isAvailable_andHasTotalPrice() throws Exception {
        Event event = createEvent("Standing Show");
        Performance perf = createPerformance(event, VenueType.STANDING);

        // standing source of truth in your CartServiceImpl is Performance fields:
        perf.setStandingAvailability(100);
        perf.setStandingPrice(21.40);
        performanceRepository.save(perf);

        mockMvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(perf.getPerformanceId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        mockMvc.perform(get("/api/cart"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
            // find the item by id == performanceId (your CartMapper sets id = perf.getPerformanceId())
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].unavailable", contains(false)))
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].quantity", contains(2)))
            // Expect TOTAL price for the cart line.
            // If your mapper still returns unit price, this test will fail (that’s good: it forces the fix).
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].price", contains(closeTo(42.80, 0.001))));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void sector_addToCart_isAvailable_andHasCategories_andTotalPrice() throws Exception {
        Event event = createEvent("Sector Show");
        Performance perf = createPerformance(event, VenueType.SECTOR);

        // Build one sector "I" with PerformanceSector
        VenueSector sector = new VenueSector();
        sector.setLayout(perf.getVenueLayout());
        sector.setName("I");
        sector.setCategory("STANDARD");
        sector.setCapacity(150);
        sector = venueSectorRepository.save(sector);

        PerformanceSector ps = new PerformanceSector();
        ps.setPerformance(perf);
        ps.setSector(sector);
        ps.setAvailable(100);
        ps.setPrice(50.87);
        performanceSectorRepository.save(ps);

        mockMvc.perform(
            post("/api/cart/addSector")
                .param("performanceId", String.valueOf(perf.getPerformanceId()))
                .param("sectorId", String.valueOf(sector.getSectorId()))
                .param("quantity", "3")
        ).andExpect(status().isOk());

        mockMvc.perform(get("/api/cart"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].unavailable", contains(false)))
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].quantity", contains(3)))
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].price", contains(closeTo(152.61, 0.001))))
            // categories is a map. We just check it contains key "I".
            .andExpect(jsonPath("$[?(@.id==" + perf.getPerformanceId() + ")].categories.I", contains(3)));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void seated_addToCart_isAvailable_andHasSeats_andTotalPrice() throws Exception {
        Event event = createEvent("Seated Show");
        Performance perf = createPerformance(event, VenueType.SEATED);

        // Create two venue seats
        VenueSeat vs1 = new VenueSeat();
        vs1.setLayout(perf.getVenueLayout());
        vs1.setRow(3);
        vs1.setSeatNumber(10);
        vs1.setCategory("REGULAR");
        vs1 = venueSeatRepository.save(vs1);

        VenueSeat vs2 = new VenueSeat();
        vs2.setLayout(perf.getVenueLayout());
        vs2.setRow(3);
        vs2.setSeatNumber(12);
        vs2.setCategory("REGULAR");
        vs2 = venueSeatRepository.save(vs2);

        // Create two performance seats (unbooked)
        PerformanceSeat ps1 = new PerformanceSeat();
        ps1.setPerformance(perf);
        ps1.setSeat(vs1);
        ps1.setBooked(false);
        ps1.setPrice(40.00);
        ps1 = performanceSeatRepository.save(ps1);

        PerformanceSeat ps2 = new PerformanceSeat();
        ps2.setPerformance(perf);
        ps2.setSeat(vs2);
        ps2.setBooked(false);
        ps2.setPrice(45.01);
        ps2 = performanceSeatRepository.save(ps2);

        // IMPORTANT:
        // Your APIs currently accept seatIds: List<Long>. In your service & repositories,
        // these IDs are used with SeatmapSeatJpaRepository.findSeat(performanceId, seatId)
        // where seatId == performanceSeatId.
        //
        // So we pass performanceSeat IDs here.
        mockMvc.perform(
            post("/api/cart/addSeats")
                .param("performanceId", String.valueOf(perf.getPerformanceId()))
                .param("seatIds", String.valueOf(ps1.getPerformanceSeatId()))
                .param("seatIds", String.valueOf(ps2.getPerformanceSeatId()))
        ).andExpect(status().isOk());

        mockMvc.perform(get("/api/cart"))
            //.andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id").value(perf.getPerformanceId()))
            .andExpect(jsonPath("$[0].unavailable").value(false))
            .andExpect(jsonPath("$[0].quantity").value(2))
            .andExpect(jsonPath("$[0].price").value(closeTo(85.01, 0.001)))
            .andExpect(jsonPath("$[0].seats", hasSize(2)))
            .andExpect(jsonPath("$[0].seats", containsInAnyOrder("Row 3 Seat 10", "Row 3 Seat 12")));

    }
}
