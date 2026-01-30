package ticketline.application.event;

import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.domain.model.Event;
import ticketline.infrastructure.Types.EventCategory;
import  ticketline.infrastructure.exception.unchecked.NotFoundException;


import java.util.List;
import java.util.stream.Stream;

/**
 * Service for managing events and performances.
 */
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


    /**
     * Reserve tickets for a performance and add them to the user's cart.
     *
     * @param userId the id of the user reserving tickets
     * @param performanceId the id of the performance
     * @param quantity the number of tickets to reserve
     */
    void reserveTickets(long userId, long performanceId, int quantity);

    /**
     * Update the popularity score for a given event.
     *
     * @param event the event to update
     * @param score the new popularity score
     */
    void setPopularityScore(Event event, int score);

    /**
     * Retrieve the top 10 events ordered by popularity score and category.
     *
     * @return a stream of EventDto objects for the top 10 events
     */
    List<EventDto> getTop10Events(EventCategory category);

}
