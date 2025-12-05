package ticketline.application;
import org.springframework.web.bind.annotation.RequestParam;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;

import java.util.List;
import java.util.stream.Stream;

public interface EventService {

    /**
     * Retrieve a stream of all available events.
     *
     * @return a Stream of EventDto objects representing all events
     */
    Stream<EventDto> getAllEvents();

    /**
     * Retrieve a single event by its identifier
     *
     * @param id the unique identifier of the event to retrieve
     * @return the EventDto for the requested event
     */
    EventDto getEventById(@RequestParam long id);

    /**
     * Reserve a number of tickets for a particular performance.
     *
     * @param userId the id of the user reserving the ticketsw
     * @param performanceId the id of the performance for which to reserve tickets
     * @param ticketQuantity the number of tickets to reserve (must be > 0)
     * @throws IllegalArgumentException if ticketQuantity is less than or equal to zero or if not enough tickets are available
     */
    void reserveTickets(@RequestParam long userId, @RequestParam long performanceId, @RequestParam int ticketQuantity);

    /**
     * Get all performances that belong to a specific event.
     *
     * @param eventId the id of the event
     * @return a Stream of PerformanceDto objects for the specified event
     * @throws IllegalArgumentException if eventId is less than or equal to zero
     */
    List<PerformanceDto> getAllPerformancesByEventId(@RequestParam long eventId);

    /**
     * Retrieve a specific performance by its identifier.
     *
     * @param performanceId the unique identifier of the performance
     * @return the PerformanceDto for the requested performance
     */
    PerformanceDto getPerformanceById(@RequestParam long performanceId);

}
