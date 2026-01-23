package ticketline.application;

import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.domain.model.Event;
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


    void reserveTickets(long userId, long performanceId, int quantity);

    void setPopularityScore(Event event, int score);

    Stream<EventDto> getTop10Events();

    long createEvent(EventCreationDto eventDto, MultipartFile image);

    long createPerformance(PerformanceCreationDto performanceCreationDto);

    void createStandingVenue(long performanceId, double price, int capacity);

    void createSeatedVenue(long performanceId, double[] prices);

    void createSectorVenue(long performanceId, int[] capacities, double[] prices);
}
