package integrationtest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Autowired
    MockMvc mvc;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    PerformanceRepository performanceRepository;

    @Autowired
    VenueLayoutRepository venueLayoutRepository;

    private Event createEvent(String title) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription("Test event description");
        event.setCategory(EventCategory.CONCERT);
        event.setDuration(120);
        event.setOrganizationName("Test Org");
        event.setImage("/media/1.jpg");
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
}
