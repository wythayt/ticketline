package ticketline.api.endpoint;

import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.search.*;
import ticketline.application.SearchService;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchEndpoint {

    private final SearchService searchService;

    public SearchEndpoint(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/organizations")
    public List<OrganizationResultDto> searchOrganizations(@RequestParam(name = "query", required = false) String query) {
        return searchService.searchOrganizations(query);
    }

    @GetMapping("/organizations/{organizationName}/events")
    public List<EventDto> getEventsByOrganization(@PathVariable("organizationName") String organizationName) {
        return searchService.getEventsByOrganization(organizationName);
    }

    @GetMapping("/locations")
    public List<LocationResultDto> searchLocations(
        @RequestParam(name = "city", required = false) String city,
        @RequestParam(name = "venue", required = false) String venue
    ) {
        return searchService.searchLocations(city, venue);
    }

    @GetMapping("/locations/performances")
    public List<PerformanceResultDto> getPerformancesByLocation(
        @RequestParam(name = "city") String city,
        @RequestParam(name = "venue") String venue
    ) {
        return searchService.getPerformancesByLocation(city, venue);
    }

    @PostMapping("/events")
    public List<EventSearchResultDto> searchEvents(@RequestBody EventSearchDto criteria) {
        return searchService.searchEvents(criteria);
    }

    @GetMapping("/events/{eventId}/performances")
    public List<PerformanceResultDto> getPerformancesByEvent(@PathVariable("eventId") Long eventId) {
        return searchService.getPerformancesByEvent(eventId);
    }

    @PostMapping("/performances")
    public List<PerformanceResultDto> searchPerformances(@RequestBody PerformanceSearchDto criteria) {
        return searchService.searchPerformances(criteria);
    }

    @GetMapping("/performances/price")
    public List<PerformanceResultDto> filterPerformancesByPrice(
        @RequestParam(name = "minPrice", required = false) Double minPrice,
        @RequestParam(name = "maxPrice", required = false) Double maxPrice
    ) {
        return searchService.filterPerformancesByPrice(minPrice, maxPrice);
    }

    @GetMapping("/events/category")
    public List<EventDto> filterEventsByCategory(@RequestParam(name = "category") EventCategory category) {
        return searchService.filterEventsByCategory(category);
    }

    @PostMapping("/performances/by-event-ids")
    public List<PerformanceResultDto> performancesByEventIds(@RequestBody PerformancesByEventIdsRequest req) {
        return searchService.performancesByEventIds(req);
    }
}

