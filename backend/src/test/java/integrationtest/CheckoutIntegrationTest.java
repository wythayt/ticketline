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
import ticketline.BackendApplication;
import ticketline.application.CheckoutService;
import ticketline.application.email.PurchaseEmailServiceImpl;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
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
class CheckoutIntegrationTest {

    private static final String TEST_EMAIL = "checkout@example.com";

    @Autowired
    MockMvc mvc;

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
    SeatmapSeatJpaRepository performanceSeatRepository;

    @Autowired
    VenueSectorRepository venueSectorRepository;

    @Autowired
    SeatmapSectorJpaRepository performanceSectorRepository;

    @Autowired
    CheckoutService checkoutService;

    @Autowired
    CheckoutSessionRepository checkoutSessionRepository;

    /**
     * Purchase email service is mocked so that integration tests
     * do not send real emails and do not fail on SMTP / TLS errors.
     */
    @MockBean
    private PurchaseEmailServiceImpl purchaseEmailService;

    @BeforeEach
    void seedUser() {
        userRepository.deleteAll();

        User user = new User();
        user.setFirstName("Checkout");
        user.setLastName("Tester");
        user.setEmail(TEST_EMAIL);
        user.setRole("CUSTOMER");
        user.setPasswordHash("hashhashhash");
        userRepository.save(user);

        // In integration tests we completely disable real email sending.
        // CheckoutServiceImpl.pay(...) will still be executed, but
        // PurchaseEmailServiceImpl.sendPurchaseEmail(...) will be a no-op.
        doNothing()
            .when(purchaseEmailService)
            .sendPurchaseEmail(any(), any(), any());
    }

    private Event createEvent(String title) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription("desc");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(120);
        event.setOrganizationName("Org");
        event.setImage("/media/1.jpg");
        event.setPopularityScore(5);
        return eventRepository.save(event);
    }

    private Performance createPerformance(Event event, VenueType type) {
        VenueLayout layout = new VenueLayout();
        layout.setType(type);
        layout = venueLayoutRepository.save(layout);

        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setCity("Vienna");
        performance.setVenue("Arena");
        performance.setDate(LocalDate.now().plusDays(5));
        performance.setTime(LocalTime.of(20, 0));
        performance.setVenueLayout(layout);
        return performanceRepository.save(performance);
    }

    private void setExpiresAt(CheckoutSession session, LocalDateTime expiresAt) {
        try {
            var field = CheckoutSession.class.getDeclaredField("expiresAt");
            field.setAccessible(true);
            field.set(session, expiresAt);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set expiresAt for test", e);
        }
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void startCheckout_reservesTickets_and_cancel_restoresAvailability() throws Exception {
        Event standingEvent = createEvent("Standing Event");
        Performance standingPerf = createPerformance(standingEvent, VenueType.STANDING);
        standingPerf.setStandingAvailability(100);
        standingPerf.setStandingPrice(35.0);
        standingPerf = performanceRepository.save(standingPerf);

        Event sectorEvent = createEvent("Sector Event");
        Performance sectorPerf = createPerformance(sectorEvent, VenueType.SECTOR);

        VenueSector venueSector = new VenueSector();
        venueSector.setLayout(sectorPerf.getVenueLayout());
        venueSector.setName("A");
        venueSector.setCategory("STANDARD");
        venueSector.setCapacity(150);
        venueSector = venueSectorRepository.save(venueSector);

        PerformanceSector performanceSector = new PerformanceSector();
        performanceSector.setPerformance(sectorPerf);
        performanceSector.setSector(venueSector);
        performanceSector.setAvailable(50);
        performanceSector.setPrice(40.0);
        performanceSector = performanceSectorRepository.save(performanceSector);

        Event seatedEvent = createEvent("Seated Event");
        Performance seatedPerf = createPerformance(seatedEvent, VenueType.SEATED);

        VenueSeat seat1 = new VenueSeat();
        seat1.setLayout(seatedPerf.getVenueLayout());
        seat1.setRow(1);
        seat1.setSeatNumber(10);
        seat1.setCategory("REGULAR");
        seat1 = venueSeatRepository.save(seat1);

        VenueSeat seat2 = new VenueSeat();
        seat2.setLayout(seatedPerf.getVenueLayout());
        seat2.setRow(1);
        seat2.setSeatNumber(11);
        seat2.setCategory("REGULAR");
        seat2 = venueSeatRepository.save(seat2);

        PerformanceSeat ps1 = new PerformanceSeat();
        ps1.setPerformance(seatedPerf);
        ps1.setSeat(seat1);
        ps1.setBooked(false);
        ps1.setPrice(25.0);
        ps1 = performanceSeatRepository.save(ps1);

        PerformanceSeat ps2 = new PerformanceSeat();
        ps2.setPerformance(seatedPerf);
        ps2.setSeat(seat2);
        ps2.setBooked(false);
        ps2.setPrice(25.0);
        ps2 = performanceSeatRepository.save(ps2);

        mvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(standingPerf.getPerformanceId()))
                .param("quantity", "3")
        ).andExpect(status().isOk());

        mvc.perform(
            post("/api/cart/addSector")
                .param("performanceId", String.valueOf(sectorPerf.getPerformanceId()))
                .param("sectorId", String.valueOf(venueSector.getSectorId()))
                .param("quantity", "2")
        ).andExpect(status().isOk());

        mvc.perform(
            post("/api/cart/addSeats")
                .param("performanceId", String.valueOf(seatedPerf.getPerformanceId()))
                .param("seatIds", String.valueOf(ps1.getPerformanceSeatId()))
                .param("seatIds", String.valueOf(ps2.getPerformanceSeatId()))
        ).andExpect(status().isOk());

        int standingBefore = performanceRepository.findByPerformanceId(standingPerf.getPerformanceId())
            .getStandingAvailability();
        int sectorBefore = performanceSectorRepository
            .findSector(sectorPerf.getPerformanceId(), venueSector.getSectorId())
            .getAvailable();

        assertThat(performanceSeatRepository.findById(ps1.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();
        assertThat(performanceSeatRepository.findById(ps2.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        int standingAfter = performanceRepository.findByPerformanceId(standingPerf.getPerformanceId())
            .getStandingAvailability();
        int sectorAfter = performanceSectorRepository
            .findSector(sectorPerf.getPerformanceId(), venueSector.getSectorId())
            .getAvailable();

        assertThat(standingAfter).isEqualTo(standingBefore - 3);
        assertThat(sectorAfter).isEqualTo(sectorBefore - 2);

        assertThat(performanceSeatRepository.findById(ps1.getPerformanceSeatId()).orElseThrow().isBooked())
            .isTrue();
        assertThat(performanceSeatRepository.findById(ps2.getPerformanceSeatId()).orElseThrow().isBooked())
            .isTrue();

        mvc.perform(post("/api/checkout/{checkoutId}/cancel", checkoutId))
            .andExpect(status().isOk());

        int standingRestored = performanceRepository.findByPerformanceId(standingPerf.getPerformanceId())
            .getStandingAvailability();
        int sectorRestored = performanceSectorRepository
            .findSector(sectorPerf.getPerformanceId(), venueSector.getSectorId())
            .getAvailable();

        assertThat(standingRestored).isEqualTo(standingBefore);
        assertThat(sectorRestored).isEqualTo(sectorBefore);

        assertThat(performanceSeatRepository.findById(ps1.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();
        assertThat(performanceSeatRepository.findById(ps2.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void startCheckout_status_then_pay_updates_status() throws Exception {
        Event standingEvent = createEvent("Standing Event");
        Performance standingPerf = createPerformance(standingEvent, VenueType.STANDING);
        standingPerf.setStandingAvailability(10);
        standingPerf.setStandingPrice(20.0);
        standingPerf = performanceRepository.save(standingPerf);

        mvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(standingPerf.getPerformanceId()))
                .param("quantity", "1")
        ).andExpect(status().isOk());

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        mvc.perform(get("/api/checkout/{checkoutId}", checkoutId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("OPEN"));

        mvc.perform(
                post("/api/checkout/{checkoutId}/pay", checkoutId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"receiptEmail":"checkout@example.com"}
                    """)
            )
            .andExpect(status().isOk());

        mvc.perform(get("/api/checkout/{checkoutId}", checkoutId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @WithMockUser(username = TEST_EMAIL)
    void expireCheckout_releasesTickets_and_setsExpiredStatus() throws Exception {
        Event standingEvent = createEvent("Standing Event");
        Performance standingPerf = createPerformance(standingEvent, VenueType.STANDING);
        standingPerf.setStandingAvailability(20);
        standingPerf.setStandingPrice(30.0);
        standingPerf = performanceRepository.save(standingPerf);

        Event sectorEvent = createEvent("Sector Event");
        Performance sectorPerf = createPerformance(sectorEvent, VenueType.SECTOR);

        VenueSector venueSector = new VenueSector();
        venueSector.setLayout(sectorPerf.getVenueLayout());
        venueSector.setName("B");
        venueSector.setCategory("STANDARD");
        venueSector.setCapacity(120);
        venueSector = venueSectorRepository.save(venueSector);

        PerformanceSector performanceSector = new PerformanceSector();
        performanceSector.setPerformance(sectorPerf);
        performanceSector.setSector(venueSector);
        performanceSector.setAvailable(40);
        performanceSector.setPrice(45.0);
        performanceSector = performanceSectorRepository.save(performanceSector);

        Event seatedEvent = createEvent("Seated Event");
        Performance seatedPerf = createPerformance(seatedEvent, VenueType.SEATED);

        VenueSeat seat1 = new VenueSeat();
        seat1.setLayout(seatedPerf.getVenueLayout());
        seat1.setRow(2);
        seat1.setSeatNumber(5);
        seat1.setCategory("REGULAR");
        seat1 = venueSeatRepository.save(seat1);

        VenueSeat seat2 = new VenueSeat();
        seat2.setLayout(seatedPerf.getVenueLayout());
        seat2.setRow(2);
        seat2.setSeatNumber(6);
        seat2.setCategory("REGULAR");
        seat2 = venueSeatRepository.save(seat2);

        PerformanceSeat ps1 = new PerformanceSeat();
        ps1.setPerformance(seatedPerf);
        ps1.setSeat(seat1);
        ps1.setBooked(false);
        ps1.setPrice(22.0);
        ps1 = performanceSeatRepository.save(ps1);

        PerformanceSeat ps2 = new PerformanceSeat();
        ps2.setPerformance(seatedPerf);
        ps2.setSeat(seat2);
        ps2.setBooked(false);
        ps2.setPrice(22.0);
        ps2 = performanceSeatRepository.save(ps2);

        mvc.perform(
            post("/api/cart/addStanding")
                .param("performanceId", String.valueOf(standingPerf.getPerformanceId()))
                .param("quantity", "4")
        ).andExpect(status().isOk());

        mvc.perform(
            post("/api/cart/addSector")
                .param("performanceId", String.valueOf(sectorPerf.getPerformanceId()))
                .param("sectorId", String.valueOf(venueSector.getSectorId()))
                .param("quantity", "3")
        ).andExpect(status().isOk());

        mvc.perform(
            post("/api/cart/addSeats")
                .param("performanceId", String.valueOf(seatedPerf.getPerformanceId()))
                .param("seatIds", String.valueOf(ps1.getPerformanceSeatId()))
                .param("seatIds", String.valueOf(ps2.getPerformanceSeatId()))
        ).andExpect(status().isOk());

        int standingBefore = performanceRepository.findByPerformanceId(standingPerf.getPerformanceId())
            .getStandingAvailability();
        int sectorBefore = performanceSectorRepository
            .findSector(sectorPerf.getPerformanceId(), venueSector.getSectorId())
            .getAvailable();

        MvcResult checkoutResult = mvc.perform(post("/api/checkout"))
            .andExpect(status().isOk())
            .andReturn();

        long checkoutId = Long.parseLong(checkoutResult.getResponse().getContentAsString());

        CheckoutSession session = checkoutSessionRepository.findById(checkoutId).orElseThrow();
        setExpiresAt(session, LocalDateTime.now().minusMinutes(15));
        checkoutSessionRepository.save(session);

        checkoutService.expireExpiredCheckouts();

        CheckoutSession expired = checkoutSessionRepository.findById(checkoutId).orElseThrow();
        assertThat(expired.getStatus().name()).isEqualTo("EXPIRED");

        int standingAfter = performanceRepository.findByPerformanceId(standingPerf.getPerformanceId())
            .getStandingAvailability();
        int sectorAfter = performanceSectorRepository
            .findSector(sectorPerf.getPerformanceId(), venueSector.getSectorId())
            .getAvailable();

        assertThat(standingAfter).isEqualTo(standingBefore);
        assertThat(sectorAfter).isEqualTo(sectorBefore);

        assertThat(performanceSeatRepository.findById(ps1.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();
        assertThat(performanceSeatRepository.findById(ps2.getPerformanceSeatId()).orElseThrow().isBooked())
            .isFalse();
    }
}
