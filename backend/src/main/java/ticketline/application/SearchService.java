package ticketline.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.search.*;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

/**
 * Service interface for searching and retrieving information about organizations,
 * events, locations, and performances.
 */
public interface SearchService {

    /**
     * Search for organizations by a partial text query.
     * The search is case-insensitive and matches substrings.
     *
     * @param query the text query used to search for organization names
     * @return a list of organizations matching the query
     */
    List<OrganizationResultDto> searchOrganizations(String query);

    /**
     * Retrieve all events associated with a given organization.
     *
     * @param organizationName the name of the organization
     * @return a list of events organized by the given organization
     */
    List<EventDto> getEventsByOrganization(String organizationName);

    /**
     * Search for available locations based on city and/or venue name.
     * Partial and case-insensitive matches are supported.
     *
     * @param city  the city name to filter by (optional)
     * @param venue the venue name to filter by (optional)
     * @return a list of matching locations
     */
    List<LocationResultDto> searchLocations(String city, String venue);

    /**
     * Retrieve all performances taking place at a specific location.
     *
     * @param city  the city of the location
     * @param venue the venue name
     * @return a list of performances at the specified location
     */
    List<PerformanceResultDto> getPerformancesByLocation(String city, String venue);

    /**
     * Search for events using a combination of search criteria.
     * All provided criteria are combined using AND logic.
     *
     * @param criteria the event search criteria
     * @return a list of events matching the given criteria
     */
    List<EventSearchResultDto> searchEvents(EventSearchDto criteria);

    /**
     * Search for events using a combination of search criteria with pagination.
     *
     * @param criteria the event search criteria
     * @param pageable pagination information
     * @return a page of events matching the given criteria
     */
    Page<EventSearchResultDto> searchEvents(EventSearchDto criteria, Pageable pageable);

    /**
     * Retrieve all performances belonging to a specific event.
     *
     * @param eventId the unique identifier of the event
     * @return a list of performances for the given event
     */
    List<PerformanceResultDto> getPerformancesByEvent(Long eventId);

    /**
     * Search for performances using a combination of search and filter criteria.
     * The search supports partial text queries and time-based filtering.
     *
     * @param criteria the performance search criteria
     * @return a list of performances matching the given criteria
     */
    List<PerformanceResultDto> searchPerformances(PerformanceSearchDto criteria);

    /**
     * Search for performances with pagination.
     *
     * @param criteria the performance search criteria
     * @param pageable pagination information
     * @return a page of performances matching the given criteria
     */
    Page<PerformanceResultDto> searchPerformances(PerformanceSearchDto criteria, Pageable pageable);

    /**
     * Filter performances by a price range.
     * The price represents the minimum available ticket price ("from price")
     * for each performance, regardless of the venue layout type.
     *
     * @param minPrice the minimum price (optional)
     * @param maxPrice the maximum price (optional)
     * @return a list of performances whose prices fall within the given range
     */
    List<PerformanceResultDto> filterPerformancesByPrice(Double minPrice, Double maxPrice);

    /**
     * Filter events by their category.
     *
     * @param category the event category to filter by
     * @return a list of events belonging to the specified category
     */
    List<EventDto> filterEventsByCategory(EventCategory category);

    /**
     * Retrieve performances for multiple event IDs.
     *
     * @param req the request containing a list of event IDs
     * @return a list of performances associated with the specified event IDs
     */
    List<PerformanceResultDto> performancesByEventIds(PerformancesByEventIdsRequest req);
}
