package ticketline.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.application.EventService;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.exception.NotFoundException;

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
     * @throws NotFoundException if event id is invalid
     */
    @GetMapping("/event")
    public EventDto getEventById(@RequestParam("eventId") long eventId) throws NotFoundException {
        return eventService.getEventById(eventId);
    }

    /**
     * Reserves a number of tickets for a performance.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @param ticketQuantity the number of tickets to reserve; must be positive
     * @throws NotFoundException if performanceId or ticketQuantity are invalid
     * @throws IllegalArgumentException if ticketQuantity is less than or equal to zero or if not enough tickets are available
     */
    @PostMapping("/reserve")
    public void reserveTickets(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("ticketQuantity") int ticketQuantity) throws NotFoundException, IllegalArgumentException {
        eventService.reserveTickets(userId, performanceId, ticketQuantity);
    }

    /**
     * Returns all performances for a given event.
     *
     * @param eventId the id of the event; must be a positive value
     * @return a stream of PerformanceDto for the specified event
     * @throws NotFoundException if eventId is invalid
     */
    @GetMapping("/allPerformances")
    public Stream<PerformanceDto> getAllPerformancesByEventId(@RequestParam("eventId") long eventId) throws NotFoundException{
        return eventService.getAllPerformancesByEventId(eventId);
    }

    /**
     * Returns the performance identified by the given performanceId.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @return the PerformanceDto for the specified performanceId
     * @throws NotFoundException if performanceId is invalid
     */
    @GetMapping("/performance")
    public PerformanceDto getPerformanceById(@RequestParam("performanceId") long performanceId) throws NotFoundException{
        return eventService.getPerformanceById(performanceId);
    }

}
