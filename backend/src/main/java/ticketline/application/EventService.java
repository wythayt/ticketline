package ticketline.application;

import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.infrastructure.exception.unchecked.ValidationException;
import  ticketline.infrastructure.exception.unchecked.NotFoundException;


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
     * @throws NotFoundException if the event with the specified id does not exist
     */
    EventDto getEventById(long id);

    /**
     * Reserve a number of tickets for a particular performance.
     *
     * @param userId the id of the user reserving the ticketsw
     * @param performanceId the id of the performance for which to reserve tickets
     * @throws ValidationException if ticketQuantity is less than or equal to zero or if not enough tickets are available
     * @throws NotFoundException if the performance or user with the specified id does not exist
     */
    void reserveTickets(long userId, long performanceId, int ticketQuantity);

    /**
     * Get all performances that belong to a specific event.
     *
     * @param eventId the id of the event
     * @return a Stream of PerformanceDto objects for the specified event
     * @throws NotFoundException if the event with the specified id does not exist
     */
    List<PerformanceDto> getAllPerformancesByEventId(long eventId);

    /**
     * Retrieve a specific performance by its identifier.
     *
     * @param performanceId the unique identifier of the performance
     * @return the PerformanceDto for the requested performance
     * @throws NotFoundException if the performance with the specified id does not exist
     */
    PerformanceDto getPerformanceById(long performanceId);

}
