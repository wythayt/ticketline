package ticketline.api.endpoint;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.search.*;
import ticketline.application.SearchService;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

/**
 * REST endpoint for search queries across events, locations, and organizations.
 */
@RestController
@RequestMapping("/api/search")
public class SearchEndpoint {

    private final SearchService searchService;

    public SearchEndpoint(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * Searches organizations by query string.
     *
     * @param query search query
     * @return organization results
     */
    @GetMapping("/organizations")
    public List<OrganizationResultDto> searchOrganizations(
        @RequestParam(name = "query", required = false) String query
    ) {
        return searchService.searchOrganizations(query);
    }

    /**
     * Returns events for a specific organization.
     *
     * @param organizationName organization name
     * @return list of events
     */
    @GetMapping("/organizations/{organizationName}/events")
    public List<EventDto> getEventsByOrganization(@PathVariable("organizationName") String organizationName) {
        return searchService.getEventsByOrganization(organizationName);
    }

    /**
     * Searches locations by city and venue.
     *
     * @param city city filter
     * @param venue venue filter
     * @return location results
     */
    @GetMapping("/locations")
    public List<LocationResultDto> searchLocations(
        @RequestParam(name = "city", required = false) String city,
        @RequestParam(name = "venue", required = false) String venue
    ) {
        return searchService.searchLocations(city, venue);
    }

    /**
     * Returns performances for a given city and venue.
     *
     * @param city city filter
     * @param venue venue filter
     * @return performance results
     */
    @GetMapping("/locations/performances")
    public List<PerformanceResultDto> getPerformancesByLocation(
        @RequestParam(name = "city") String city,
        @RequestParam(name = "venue") String venue
    ) {
        return searchService.getPerformancesByLocation(city, venue);
    }

    /**
     * Search for events using a combination of criteria with pagination support.
     * <p>
     * NOTE: We keep the criteria in the request body (POST) and pass pagination
     * parameters via query params ("page" and "size").
     *
     * @param criteria search criteria
     * @param page     zero-based page index (optional, default 0)
     * @param size     page size (optional, default 12)
     * @return page of matching events
     */
    @PostMapping("/events")
    public Page<EventSearchResultDto> searchEvents(
        @RequestBody EventSearchDto criteria,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "12") int size
    ) {
        page = Math.max(page, 0);
        size = (size <= 0) ? 12 : size;

        // NOTE: Pagination is applied in-memory in SearchServiceImpl (dev-like behavior),
        // but the API still returns a Page so the frontend can keep its pagination UI.
        return searchService.searchEvents(criteria, PageRequest.of(page, size));
    }

    /**
     * Returns performances for a given event.
     *
     * @param eventId event identifier
     * @return performance results
     */
    @GetMapping("/events/{eventId}/performances")
    public List<PerformanceResultDto> getPerformancesByEvent(@PathVariable("eventId") Long eventId) {
        return searchService.getPerformancesByEvent(eventId);
    }

    /**
     * Search for performances using a combination of criteria with pagination support.
     * <p>
     * NOTE: We keep the criteria in the request body (POST) and pass pagination
     * parameters via query params ("page" and "size").
     *
     * @param criteria search criteria
     * @param page     zero-based page index (optional, default 0)
     * @param size     page size (optional, default 12)
     * @return page of matching performances
     */
    @PostMapping("/performances")
    public Page<PerformanceResultDto> searchPerformances(
        @RequestBody PerformanceSearchDto criteria,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "12") int size
    ) {
        page = Math.max(page, 0);
        size = (size <= 0) ? 12 : size;

        return searchService.searchPerformances(criteria, PageRequest.of(page, size));
    }

    /**
     * Filters performances by price range.
     *
     * @param minPrice minimum price filter
     * @param maxPrice maximum price filter
     * @return filtered performance results
     */
    @GetMapping("/performances/price")
    public List<PerformanceResultDto> filterPerformancesByPrice(
        @RequestParam(name = "minPrice", required = false) Double minPrice,
        @RequestParam(name = "maxPrice", required = false) Double maxPrice
    ) {
        return searchService.filterPerformancesByPrice(minPrice, maxPrice);
    }

    /**
     * Filters events by category.
     *
     * @param category event category
     * @return list of events
     */
    @GetMapping("/events/category")
    public List<EventDto> filterEventsByCategory(@RequestParam(name = "category") EventCategory category) {
        return searchService.filterEventsByCategory(category);
    }

    @PostMapping("/performances/by-event-ids")
    public List<PerformanceResultDto> performancesByEventIds(@RequestBody PerformancesByEventIdsRequest req) {
        return searchService.performancesByEventIds(req);
    }
}

