package ticketline.application.event;

import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.PerformanceCreationDto;

import java.util.List;

/**
 * Service for creating events and performances.
 */
public interface EventCreationService {
    /**
     * Create a new event from the provided DTO and image.
     *
     * @param eventDto the event data
     * @param image the event image file
     * @return the id of the created event
     */
    long createEvent(EventCreationDto eventDto, MultipartFile image);

    /**
     * Create a new performance for an event.
     *
     * @param performanceCreationDto the performance data
     * @return the id of the created performance
     */
    long createPerformance(PerformanceCreationDto performanceCreationDto);

    /**
     * Create a standing venue layout for a performance.
     *
     * @param performanceId the performance id
     * @param price the standing ticket price
     * @param capacity the standing capacity
     */
    void createStandingVenue(long performanceId, double price, int capacity);

    /**
     * Create a seated venue layout and seatmap for a performance.
     *
     * @param performanceId the performance id
     * @param prices an array of row prices (size 5)
     */
    void createSeatedVenue(long performanceId, double[] prices);

    /**
     * Create a sector venue layout and sector map for a performance.
     *
     * @param performanceId the performance id
     * @param capacities an array of capacities per sector (size 12)
     * @param prices an array of prices per sector (size 12)
     */
    void createSectorVenue(long performanceId, int[] capacities, double[] prices);

    /**
     * Retrieve all event titles.
     *
     * @return a list of event titles
     */
    List<String> getAllEventTitles();
}
