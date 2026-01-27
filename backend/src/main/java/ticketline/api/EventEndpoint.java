package ticketline.api;

import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.application.EventService;
import ticketline.infrastructure.Types.EventCategory;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.application.event.EventCreationService;
import ticketline.application.event.EventService;

import java.util.List;
import java.util.stream.Stream;


@RestController
@RequestMapping("/api/events")
public class EventEndpoint {
    private final EventService eventService;
    private final EventCreationService eventCreationService;
    private final String BASE_URL = "/api/events";

    public EventEndpoint(EventService eventService, EventCreationService eventCreationService) {
        this.eventService = eventService;
        this.eventCreationService = eventCreationService;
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

    /**
     * Returns all event titles.
     *
     * @return a list of event titles
     */
    @GetMapping("/titles")
    public List<String> getAllEventTitles(){
        return eventCreationService.getAllEventTitles();
    }

    /**
     * Returns the top 10 events by popularity score.
     *
     * @return a stream of EventDto for the top 10 events
     */
    @GetMapping("/top10")
    public List<EventDto> getTop10Events(
        @RequestParam(name = "category", required = false) EventCategory category
    ){
        return eventService.getTop10Events(category);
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

    /**
     * Creates a new event with an image.
     *
     * @param eventDto the event creation payload
     * @param image the uploaded event image
     * @return the id of the created event
     */
    @PostMapping(value = "/createEvent", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public long createEvent(@RequestPart("eventCreationDto") EventCreationDto eventDto,
                                @RequestPart("image") MultipartFile image) {
        return eventCreationService.createEvent(eventDto, image);
    }

    /**
     * Creates a new performance for an event.
     *
     * @param performanceCreationDto the performance creation payload
     * @return the id of the created performance
     */
    @PostMapping("/createPerformance")
    public long createPerformance(@RequestBody PerformanceCreationDto performanceCreationDto) {
        return eventCreationService.createPerformance(performanceCreationDto);
    }

    /**
     * Creates a standing venue layout for a performance.
     *
     * @param performanceId the performance id
     * @param price the standing ticket price
     * @param capacity the standing capacity
     */
    @PostMapping("/createStandingVenue")
    public void createStandingVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("price") double price,
                                    @RequestParam("capacity") int capacity) {
        eventCreationService.createStandingVenue(performanceId, price, capacity);
    }

    /**
     * Creates a seated venue layout and seatmap for a performance.
     *
     * @param performanceId the performance id
     * @param prices an array of row prices (size 5)
     */
    @PostMapping("/createSeatedVenue")
    public void createSeatedVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("prices") double[] prices) {
        eventCreationService.createSeatedVenue(performanceId, prices);
    }


    /**
     * Creates a sector venue layout and sector map for a performance.
     *
     * @param performanceId the performance id
     * @param capacities an array of capacities per sector (size 12)
     * @param prices an array of prices per sector (size 12)
     */
    @PostMapping("/createSectorVenue")
    public void createSectorVenue(@RequestParam("performanceId") long performanceId,
                                    @RequestParam("capacities") int[] capacities,
                                    @RequestParam("prices") double[] prices) {
        eventCreationService.createSectorVenue(performanceId, capacities, prices);
    }
}
