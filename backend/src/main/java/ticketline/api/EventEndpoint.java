package ticketline.api;

import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.application.EventService;
import ticketline.infrastructure.Types.EventCategory;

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

}
