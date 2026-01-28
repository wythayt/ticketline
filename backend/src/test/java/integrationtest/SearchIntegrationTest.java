package integrationtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.*;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ticketline.BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
class SearchIntegrationTest {

    @Autowired MockMvc mockMvc;

    @Autowired EventRepository eventRepository;
    @Autowired PerformanceRepository performanceRepository;
    @Autowired VenueLayoutRepository venueLayoutRepository;
    @Autowired SeatmapSeatJpaRepository performanceSeatRepository;
    @Autowired SeatmapSectorJpaRepository performanceSectorRepository;
    @Autowired VenueSectorRepository venueSectorRepository;
    @Autowired VenueSeatRepository venueSeatRepository;

    private Event eventConcert;

    @BeforeEach
    void seedBase() {
        eventConcert = new Event();
        eventConcert.setTitle("Rock Concert");
        eventConcert.setDescription("Desc");
        eventConcert.setOrganizationName("Org");
        eventConcert.setImage("img");
        eventConcert.setCategory(EventCategory.CONCERT);

        eventConcert.setDuration(90); //important: @Positive
        eventConcert.setPopularityScore(5);

        eventConcert = eventRepository.save(eventConcert);
    }

    @Test
    void searchLocations_returnsDistinctLocations() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        layout = venueLayoutRepository.save(layout);

        Performance p1 = new Performance();
        p1.setEvent(eventConcert);
        p1.setVenueLayout(layout);
        p1.setCity("Vienna");
        p1.setVenue("Stadthalle");
        p1.setDate(LocalDate.of(2026, 1, 10));
        p1.setTime(LocalTime.of(20, 0));
        p1.setStandingPrice(50.0);
        p1.setStandingAvailability(100);
        performanceRepository.save(p1);

        Performance p2 = new Performance();
        p2.setEvent(eventConcert);
        p2.setVenueLayout(layout);
        p2.setCity("Vienna");
        p2.setVenue("Stadthalle");
        p2.setDate(LocalDate.of(2026, 1, 11));
        p2.setTime(LocalTime.of(20, 0));
        p2.setStandingPrice(60.0);
        p2.setStandingAvailability(50);
        performanceRepository.save(p2);

        mockMvc.perform(get("/api/search/locations")
                            .param("city", "Vienna"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].city", is("Vienna")))
            .andExpect(jsonPath("$[0].venue", is("Stadthalle")));
    }

    @Test
    void filterPerformancesByPrice_standing_returnsFromPriceAndAvailability() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        layout = venueLayoutRepository.save(layout);

        Performance p = new Performance();
        p.setEvent(eventConcert);
        p.setVenueLayout(layout);
        p.setCity("Vienna");
        p.setVenue("Stadthalle");
        p.setDate(LocalDate.of(2026, 1, 10));
        p.setTime(LocalTime.of(20, 0));
        p.setStandingPrice(55.0);
        p.setStandingAvailability(123);
        p = performanceRepository.save(p);

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "50")
                            .param("maxPrice", "60"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].performanceId", is(p.getPerformanceId().intValue())))
            .andExpect(jsonPath("$[0].fromPrice", is(55.0)))
            .andExpect(jsonPath("$[0].availability", is(123)))
            .andExpect(jsonPath("$[0].venueType", is("STANDING")))
            .andExpect(jsonPath("$[0].eventName", is("Rock Concert")));
    }

    @Test
    void filterPerformancesByPrice_seated_usesMinAvailableSeatPriceAndCount() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SEATED);
        layout = venueLayoutRepository.save(layout);

        // create venue seats (PERFORMANCE_SEAT.venue_seat_id is typically NOT NULL)
        VenueSeat vs1 = new VenueSeat();
        vs1.setLayout(layout);
        vs1.setRow(1);
        vs1.setSeatNumber(1);
        vs1.setCategory("STANDARD");
        vs1 = venueSeatRepository.save(vs1);

        VenueSeat vs2 = new VenueSeat();
        vs2.setLayout(layout);
        vs2.setRow(1);
        vs2.setSeatNumber(2);
        vs2.setCategory("STANDARD");
        vs2 = venueSeatRepository.save(vs2);

        VenueSeat vs3 = new VenueSeat();
        vs3.setLayout(layout);
        vs3.setRow(1);
        vs3.setSeatNumber(3);
        vs3.setCategory("STANDARD");
        vs3 = venueSeatRepository.save(vs3);

        Performance p = new Performance();
        p.setEvent(eventConcert);
        p.setVenueLayout(layout);
        p.setCity("Vienna");
        p.setVenue("Opera");
        p.setDate(LocalDate.of(2026, 1, 10));
        p.setTime(LocalTime.of(20, 0));
        p = performanceRepository.save(p);

        // seats: booked true(30), free(25), free(40) => fromPrice=25, availability=2
        PerformanceSeat s1 = new PerformanceSeat();
        s1.setPerformance(p);
        s1.setSeat(vs1);
        s1.setBooked(true);
        s1.setPrice(30.0);
        performanceSeatRepository.save(s1);

        PerformanceSeat s2 = new PerformanceSeat();
        s2.setPerformance(p);
        s2.setSeat(vs2);
        s2.setBooked(false);
        s2.setPrice(25.0);
        performanceSeatRepository.save(s2);

        PerformanceSeat s3 = new PerformanceSeat();
        s3.setPerformance(p);
        s3.setSeat(vs3);
        s3.setBooked(false);
        s3.setPrice(40.0);
        performanceSeatRepository.save(s3);

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "20")
                            .param("maxPrice", "30"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].performanceId", is(p.getPerformanceId().intValue())))
            .andExpect(jsonPath("$[0].fromPrice", is(25.0)))
            .andExpect(jsonPath("$[0].availability", is(2)))
            .andExpect(jsonPath("$[0].venueType", is("SEATED")));
    }


    @Test
    void filterPerformancesByPrice_sector_usesMinAvailableSectorPriceAndSum() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SECTOR);
        layout = venueLayoutRepository.save(layout);

        //create sectors (must exist because PERFORMANCE_SECTOR.sector_id is NOT NULL)
        VenueSector s1 = new VenueSector();
        s1.setLayout(layout);
        s1.setName("Sector A");
        s1 = venueSectorRepository.save(s1);

        VenueSector s2 = new VenueSector();
        s2.setLayout(layout);
        s2.setName("Sector B");
        s2 = venueSectorRepository.save(s2);

        VenueSector s3 = new VenueSector();
        s3.setLayout(layout);
        s3.setName("Sector C");
        s3 = venueSectorRepository.save(s3);

        Performance p = new Performance();
        p.setEvent(eventConcert);
        p.setVenueLayout(layout);
        p.setCity("Graz");
        p.setVenue("Arena");
        p.setDate(LocalDate.of(2026, 1, 12));
        p.setTime(LocalTime.of(19, 30));
        p = performanceRepository.save(p);

        // sectors: available 0(price 10), available 50(price 35), available 70(price 30)
        // => fromPrice = 30, availability = 120

        PerformanceSector ps1 = new PerformanceSector();
        ps1.setPerformance(p);
        ps1.setSector(s1);          //REQUIRED
        ps1.setAvailable(0);
        ps1.setPrice(10.0);
        performanceSectorRepository.save(ps1);

        PerformanceSector ps2 = new PerformanceSector();
        ps2.setPerformance(p);
        ps2.setSector(s2);
        ps2.setAvailable(50);
        ps2.setPrice(35.0);
        performanceSectorRepository.save(ps2);

        PerformanceSector ps3 = new PerformanceSector();
        ps3.setPerformance(p);
        ps3.setSector(s3);
        ps3.setAvailable(70);
        ps3.setPrice(30.0);
        performanceSectorRepository.save(ps3);

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "29")
                            .param("maxPrice", "31"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].performanceId", is(p.getPerformanceId().intValue())))
            .andExpect(jsonPath("$[0].fromPrice", is(30.0)))
            .andExpect(jsonPath("$[0].availability", is(120)))
            .andExpect(jsonPath("$[0].venueType", is("SECTOR")));
    }


    @Test
    void filterPerformancesByPrice_returnsEmptyWhenNoMatches() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SEATED);
        layout = venueLayoutRepository.save(layout);

        Performance p = new Performance();
        p.setEvent(eventConcert);
        p.setVenueLayout(layout);
        p.setCity("Vienna");
        p.setVenue("Opera");
        p.setDate(LocalDate.of(2026, 1, 10));
        p.setTime(LocalTime.of(20, 0));
        p = performanceRepository.save(p);

        // Create a real venue seat because performance_seat.seat_id is NOT NULL
        VenueSeat vs1 = new VenueSeat();
        vs1.setLayout(layout);
        vs1.setRow(1);
        vs1.setSeatNumber(1);
        vs1.setCategory("STANDARD");
        vs1 = venueSeatRepository.save(vs1);

        // free seat price = 25 -> fromPrice = 25
        PerformanceSeat s1 = new PerformanceSeat();
        s1.setPerformance(p);
        s1.setSeat(vs1);        // <<< IMPORTANT
        s1.setBooked(false);
        s1.setPrice(25.0);
        performanceSeatRepository.save(s1);

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "100")
                            .param("maxPrice", "200"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }



    @Test
    void filterPerformancesByPrice_includesBoundaryValues() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SEATED);
        layout = venueLayoutRepository.save(layout);

        Performance p = new Performance();
        p.setEvent(eventConcert);
        p.setVenueLayout(layout);
        p.setCity("Vienna");
        p.setVenue("Opera");
        p.setDate(LocalDate.of(2026, 1, 11));
        p.setTime(LocalTime.of(20, 0));
        p = performanceRepository.save(p);

        // create venue seat because performance_seat.seat_id is NOT NULL
        VenueSeat vs1 = new VenueSeat();
        vs1.setLayout(layout);
        vs1.setRow(1);
        vs1.setSeatNumber(1);
        vs1.setCategory("STANDARD");
        vs1 = venueSeatRepository.save(vs1);

        // free seat price = 30 -> fromPrice = 30
        PerformanceSeat s1 = new PerformanceSeat();
        s1.setPerformance(p);
        s1.setSeat(vs1);       // IMPORTANT
        s1.setBooked(false);
        s1.setPrice(30.0);
        performanceSeatRepository.save(s1);

        // exact boundary query: 30..30 -> should include
        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "30")
                            .param("maxPrice", "30"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].performanceId", is(p.getPerformanceId().intValue())))
            .andExpect(jsonPath("$[0].fromPrice", is(30.0)))
            .andExpect(jsonPath("$[0].availability", is(1)))
            .andExpect(jsonPath("$[0].venueType", is("SEATED")));
    }

    @Test
    void filterPerformancesByPrice_returnsMultiplePerformances() throws Exception {
        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SEATED);
        layout = venueLayoutRepository.save(layout);

        Performance p1 = new Performance();
        p1.setEvent(eventConcert);
        p1.setVenueLayout(layout);
        p1.setCity("Vienna");
        p1.setVenue("Opera");
        p1.setDate(LocalDate.of(2026, 1, 12));
        p1.setTime(LocalTime.of(19, 0));
        p1 = performanceRepository.save(p1);

        VenueSeat p1vs1 = new VenueSeat();
        p1vs1.setLayout(layout);
        p1vs1.setRow(1);
        p1vs1.setSeatNumber(1);
        p1vs1.setCategory("STANDARD");
        p1vs1 = venueSeatRepository.save(p1vs1);

        PerformanceSeat p1s1 = new PerformanceSeat();
        p1s1.setPerformance(p1);
        p1s1.setSeat(p1vs1);   // IMPORTANT
        p1s1.setBooked(false);
        p1s1.setPrice(25.0);
        performanceSeatRepository.save(p1s1);

        Performance p2 = new Performance();
        p2.setEvent(eventConcert);
        p2.setVenueLayout(layout);
        p2.setCity("Vienna");
        p2.setVenue("Opera");
        p2.setDate(LocalDate.of(2026, 1, 13));
        p2.setTime(LocalTime.of(19, 0));
        p2 = performanceRepository.save(p2);

        VenueSeat p2vs1 = new VenueSeat();
        p2vs1.setLayout(layout);
        p2vs1.setRow(1);
        p2vs1.setSeatNumber(2);
        p2vs1.setCategory("STANDARD");
        p2vs1 = venueSeatRepository.save(p2vs1);

        PerformanceSeat p2s1 = new PerformanceSeat();
        p2s1.setPerformance(p2);
        p2s1.setSeat(p2vs1);   // IMPORTANT
        p2s1.setBooked(false);
        p2s1.setPrice(40.0);
        performanceSeatRepository.save(p2s1);

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "20")
                            .param("maxPrice", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[*].performanceId",
                                containsInAnyOrder(
                                    p1.getPerformanceId().intValue(),
                                    p2.getPerformanceId().intValue()
                                )));
    }


}
