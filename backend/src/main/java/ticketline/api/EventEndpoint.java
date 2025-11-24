package ticketline.api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;

import java.util.stream.Stream;

//todo write urls

@RestController
@RequestMapping
public class EventEndpoint {

    /**
     * Returns a stream of all events.
     *
     * @return a stream of EventDto containing all events
     */
    @GetMapping
    public Stream<EventDto> getAllEvents(){
        return null;
    }


    /**
     * Returns the event identified by the given id.
     *
     * @param id the id of the event; must be a positive value
     * @return the EventDto for the specified id
     * @throws IllegalArgumentException if event id is invalid
     */
    @GetMapping
    public EventDto getEventById(@RequestParam long id) throws IllegalArgumentException{
        return null;
    }

    /**
     * Reserves a number of tickets for a performance.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @param ticketQuantity the number of tickets to reserve; must be positive
     * @throws IllegalArgumentException if performanceId or ticketQuantity are invalid
     */
    @PostMapping
    public void reserveTickets(@RequestParam long performanceId, @RequestParam int ticketQuantity) throws IllegalArgumentException{
    }

    /**
     * Returns all performances for a given event.
     *
     * @param eventId the id of the event; must be a positive value
     * @return a stream of PerformanceDto for the specified event
     * @throws IllegalArgumentException if eventId is invalid
     */
    @GetMapping
    public Stream<PerformanceDto> getAllPerformancesByEventId(@RequestParam long eventId) throws IllegalArgumentException{
        return null;
    }

    /**
     * Returns the performance identified by the given performanceId.
     *
     * @param performanceId the id of the performance; must be a positive value
     * @return the PerformanceDto for the specified performanceId
     * @throws IllegalArgumentException if performanceId is invalid
     */
    @GetMapping
    public PerformanceDto getPerformanceById(@RequestParam long performanceId) throws IllegalArgumentException{
        return null;
    }

}
