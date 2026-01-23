package ticketline.api;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.application.EventService;

import java.util.List;
import java.util.stream.Stream;


@RestController
@RequestMapping("/api/events")
public class EventEndpoint {
    private final EventService eventService;
    private final String BASE_URL = "/api/events";

    public EventEndpoint(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Returns a stream of all events.
     *
     * @return a stream of EventDto containing all events
     */
    @GetMapping
    public Stream<EventDto> getAllEvents(){
        return eventService.getAllEvents();
    }

    @GetMapping("/top10")
    public Stream<EventDto> getTop10Events(){
        return eventService.getTop10Events();
    }


    /**
     * Returns the event identified by the given id.
     *
     * @return the EventDto for the specified id
     */
    @GetMapping("/event")
    public EventDto getEventById(@RequestParam("eventId") long eventId) {
        return eventService.getEventById(eventId);
    }

    /**
     * Returns all performances for a given event.
     *
     * @return a stream of PerformanceDto for the specified event
     */
    @GetMapping("/allPerformances")
    public List<PerformanceDto> getAllPerformancesByEventId(
        @RequestParam("eventId") long eventId
    ) {
        return eventService.getAllPerformancesByEventId(eventId);
    }

    /**
     * Returns the performance identified by the given performanceId.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @return the PerformanceDto for the specified performanceId
     */
    @GetMapping("/performance")
    public PerformanceDto getPerformanceById(@RequestParam("performanceId") long performanceId) {
        return eventService.getPerformanceById(performanceId);
    }

    @PostMapping(value = "/createEvent", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public long createEvent(@RequestPart("eventCreationDto") EventCreationDto eventDto,
                                @RequestPart("image") MultipartFile image) {
        return eventService.createEvent(eventDto, image);
    }

    @PostMapping("/createPerformance")
    public long createPerformance(@RequestParam("performanceCreationDto") PerformanceCreationDto performanceCreationDto) {
        return eventService.createPerformance(performanceCreationDto);
    }

    @PostMapping("/createStandingVenue")
    public void createStandingVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("price") double price,
                                    @RequestParam("capacity") int capacity) {
        eventService.createStandingVenue(performanceId, price, capacity);
    }

    @PostMapping("/createSeatedVenue")
    public void createSeatedVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("prices") double[] prices) {
        eventService.createSeatedVenue(performanceId, prices);
    }


    @PostMapping("/createSectorVenue")
    public void createSectorVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("capacities") int[] capacities,
                                    @RequestParam("prices") double[] prices) {
        eventService.createSectorVenue(performanceId, capacities, prices);
    }
}
