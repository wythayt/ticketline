package integrationtest.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
public class EventCreationIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    VenueLayoutRepository venueLayoutRepository;

    @Autowired
    SeatmapSeatJpaRepository seatmapSeatRepository;

    @Autowired
    SeatmapSectorJpaRepository seatmapSectorRepository;

    @TempDir
    static Path tempMediaDir;

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("storage.media.base-path", () -> tempMediaDir.toString());
    }

    private Event createEventEntity() {
        Event event = new Event();
        event.setTitle("Integration Event");
        event.setDescription("Event description");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(120);
        event.setOrganizationName("Test Org");
        event.setImage("/media/seed.jpg");
        event.setPopularityScore(1);
        return eventRepository.save(event);
    }

    private Performance createPerformanceEntity(Event event) {
        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setCity("Vienna");
        performance.setVenue("Arena");
        performance.setDate(LocalDate.now().plusDays(3));
        performance.setTime(LocalTime.of(19, 30));
        return performanceRepository.save(performance);
    }

    @Test
    void createEvent_persistsEvent_andStoresImage() throws Exception {
        EventCreationDto dto = new EventCreationDto(
            "Spring Fest",
            "Integration test event",
            "CONCERT",
            95,
            "Event Org"
        );

        MockMultipartFile dtoPart = new MockMultipartFile(
            "eventCreationDto",
            "event.json",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(dto)
        );

        byte[] imageBytes = "fake-png".getBytes();
        MockMultipartFile imagePart = new MockMultipartFile(
            "image",
            "event.png",
            "image/png",
            imageBytes
        );

        String responseBody = mvc.perform(
                multipart("/api/events/createEvent")
                    .file(dtoPart)
                    .file(imagePart)
            )
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        long eventId = Long.parseLong(responseBody.trim());
        Event saved = eventRepository.findById(eventId).orElseThrow();

        assertThat(saved.getTitle()).isEqualTo("Spring Fest");
        assertThat(saved.getDescription()).isEqualTo("Integration test event");
        assertThat(saved.getOrganizationName()).isEqualTo("Event Org");
        assertThat(saved.getImage()).isNotBlank();

        Path storedImage = tempMediaDir.resolve(saved.getImage());
        assertThat(Files.exists(storedImage)).isTrue();
        assertThat(Files.readAllBytes(storedImage)).isEqualTo(imageBytes);
    }

    @Test
    void createEvent_rejectsInvalidPayload() throws Exception {
        EventCreationDto dto = new EventCreationDto(
            "",
            "Integration test event",
            "CONCERT",
            95,
            "Event Org"
        );

        MockMultipartFile dtoPart = new MockMultipartFile(
            "eventCreationDto",
            "event.json",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(dto)
        );

        MockMultipartFile imagePart = new MockMultipartFile(
            "image",
            "event.png",
            "image/png",
            "fake-png".getBytes()
        );

        mvc.perform(
                multipart("/api/events/createEvent")
                    .file(dtoPart)
                    .file(imagePart)
            )
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void createStandingVenue_setsAvailability_andPrice_andLayout() throws Exception {
        Event event = createEventEntity();
        Performance performance = createPerformanceEntity(event);

        mvc.perform(
                post("/api/events/createStandingVenue")
                    .param("performanceId", String.valueOf(performance.getPerformanceId()))
                    .param("price", "44.50")
                    .param("capacity", "500")
            )
            .andExpect(status().isOk());

        Performance updated = performanceRepository.findById(performance.getPerformanceId()).orElseThrow();

        assertThat(updated.getStandingPrice()).isEqualTo(44.50);
        assertThat(updated.getStandingAvailability()).isEqualTo(500);
        assertThat(updated.getVenueLayout()).isNotNull();
        assertThat(updated.getVenueLayout().getType()).isEqualTo(VenueType.STANDING);
        assertThat(venueLayoutRepository.count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void createSeatedVenue_createsSeatmap_withRowPrices() throws Exception {
        Event event = createEventEntity();
        Performance performance = createPerformanceEntity(event);

        mvc.perform(
                post("/api/events/createSeatedVenue")
                    .param("performanceId", String.valueOf(performance.getPerformanceId()))
                    .param("prices", "10", "20", "30", "40", "50")
            )
            .andExpect(status().isOk());

        Performance updated = performanceRepository.findById(performance.getPerformanceId()).orElseThrow();
        List<PerformanceSeat> seats = seatmapSeatRepository.findSeatsByPerformance(performance.getPerformanceId());

        assertThat(updated.getVenueLayout()).isNotNull();
        assertThat(updated.getVenueLayout().getType()).isEqualTo(VenueType.SEATED);
        assertThat(seats).hasSize(100);

        double row1Price = priceForRow(seats, 1);
        double row10Price = priceForRow(seats, 10);

        assertThat(row1Price).isEqualTo(10.0);
        assertThat(row10Price).isEqualTo(50.0);
    }

    @Test
    void createSectorVenue_createsSectors_withCapacitiesAndPrices() throws Exception {
        Event event = createEventEntity();
        Performance performance = createPerformanceEntity(event);

        String[] prices = {"15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26"};
        String[] capacities = {"100", "110", "120", "130", "140", "150", "160", "170", "180", "190", "200", "210"};

        mvc.perform(
                post("/api/events/createSectorVenue")
                    .param("performanceId", String.valueOf(performance.getPerformanceId()))
                    .param("capacities", capacities)
                    .param("prices", prices)
            )
            .andExpect(status().isOk());

        Performance updated = performanceRepository.findById(performance.getPerformanceId()).orElseThrow();
        List<PerformanceSector> sectors = seatmapSectorRepository.findSectorsByPerformance(performance.getPerformanceId());

        assertThat(updated.getVenueLayout()).isNotNull();
        assertThat(updated.getVenueLayout().getType()).isEqualTo(VenueType.SECTOR);
        assertThat(sectors).hasSize(12);

        PerformanceSector sectorK = sectors.stream()
            .filter(sector -> "K".equals(sector.getSector().getName()))
            .findFirst()
            .orElseThrow();

        assertThat(sectorK.getSector().getCategory()).isEqualTo("FAN_ZONE");
        assertThat(sectorK.getSector().getCapacity()).isEqualTo(200);
        assertThat(sectorK.getAvailable()).isEqualTo(200);
        assertThat(sectorK.getPrice()).isEqualTo(25.0);
    }

    private double priceForRow(List<PerformanceSeat> seats, int row) {
        return seats.stream()
            .filter(seat -> seat.getSeat().getRow() == row)
            .mapToDouble(PerformanceSeat::getPrice)
            .findFirst()
            .orElseThrow();
    }
}
