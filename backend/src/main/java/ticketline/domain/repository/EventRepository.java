package ticketline.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RequestParam;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.domain.model.Event;

import java.util.stream.Stream;


public interface EventRepository extends JpaRepository<Event, Integer> {

    /**
     * Retrieve a stream of all available events.
     *
     * @return Stream of EventDto objects representing all events
     */
    Stream<EventDto> getAllEvents();

    /**
     * Retrieve a single event by its identifier.
     *
     * @param id the unique identifier of the event to retrieve
     * @return the EventDto for the requested event
     * @throws IllegalArgumentException if id is invalid
     */
    EventDto getEventById(@RequestParam long id) throws IllegalArgumentException;

    /**
     * Reserve a number of tickets for a particular performance.
     *
     * @param performanceId the id of the performance for which to reserve tickets
     * @param ticketQuantity the number of tickets to reserve (must be > 0)
     * @throws IllegalArgumentException if performanceId is invalid
     */
    void reserveTickets(@RequestParam long performanceId, @RequestParam int ticketQuantity) throws IllegalArgumentException;

    /**
     * Get all performances that belong to a specific event.
     *
     * @param eventId the id of the event
     * @return a Stream of PerformanceDto objects for the specified event
     * @throws IllegalArgumentException if eventId is invalid
     */
    Stream<PerformanceDto> getAllPerformancesByEventId(@RequestParam long eventId) throws IllegalArgumentException;

    /**
     * Retrieve a specific performance by its identifier.
     *
     * @param performanceId the unique identifier of the performance
     * @return the PerformanceDto for the requested performance
     * @throws IllegalArgumentException if performanceId is invalid
     */
    PerformanceDto getPerformanceById(@RequestParam long performanceId) throws IllegalArgumentException;

    Event findByEventId(Long eventId);
}
