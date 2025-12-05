package ticketline.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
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


    /**
     * Returns the event identified by the given id.
     *
     * @param eventId the id of the event; must be a positive value
     * @return the EventDto for the specified id
     */
    @GetMapping("/event")
    public EventDto getEventById(@RequestParam("eventId") long eventId) {
        return eventService.getEventById(eventId);
    }

    /**
     * Reserves a number of tickets for a performance.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @param ticketQuantity the number of tickets to reserve; must be positive
     * @throws IllegalArgumentException if ticketQuantity is less than or equal to zero or if not enough tickets are available
     */
    @PostMapping("/reserve")
    public void reserveTickets(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("ticketQuantity") int ticketQuantity) {
        eventService.reserveTickets(userId, performanceId, ticketQuantity);
    }

    /**
     * Returns all performances for a given event.
     *
     * @param eventId the id of the event; must be a positive value
     * @return a stream of PerformanceDto for the specified event
     */
    @GetMapping("/allPerformances")
    public List<PerformanceDto> getAllPerformancesByEventId(@RequestParam("eventId") long eventId) {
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
