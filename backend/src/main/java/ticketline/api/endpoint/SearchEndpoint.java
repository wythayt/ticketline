package ticketline.api.endpoint;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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
    public Page<EventSearchResultDto> searchEvents(
        @RequestBody EventSearchDto criteria,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "12") int size
    ) {
        List<EventSearchResultDto> items = searchService.searchEvents(criteria);
        return toPage(items, page, size);
    }

    @GetMapping("/events/{eventId}/performances")
    public List<PerformanceResultDto> getPerformancesByEvent(@PathVariable("eventId") Long eventId) {
        return searchService.getPerformancesByEvent(eventId);
    }

    @PostMapping("/performances")
    public Page<PerformanceResultDto> searchPerformances(
        @RequestBody PerformanceSearchDto criteria,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "12") int size
    ) {
        List<PerformanceResultDto> items = searchService.searchPerformances(criteria);
        return toPage(items, page, size);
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

    @GetMapping("/performances/by-event-ids")
    public List<PerformanceResultDto> performancesByEventIdsGet(
        @RequestParam(name = "eventIds", required = false) List<Long> eventIds,
        @RequestParam(name = "city", required = false) String city,
        @RequestParam(name = "venue", required = false) String venue,
        @RequestParam(name = "date", required = false) String date,
        @RequestParam(name = "time", required = false) String time,
        @RequestParam(name = "minPrice", required = false) Double minPrice,
        @RequestParam(name = "maxPrice", required = false) Double maxPrice
    ) {
        if (eventIds == null || eventIds.isEmpty()) {
            return List.of();
        }
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(eventIds);
        req.setCity(city);
        req.setVenue(venue);
        req.setDate(date);
        req.setTime(time);
        req.setMinPrice(minPrice);
        req.setMaxPrice(maxPrice);
        return searchService.performancesByEventIds(req);
    }

    private <T> Page<T> toPage(List<T> items, int page, int size) {
        if (page < 0) page = 0;
        if (size <= 0) size = 12;
        if (items == null || items.isEmpty()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size), 0);
        }
        int fromIndex = page * size;
        if (fromIndex >= items.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size), items.size());
        }
        int toIndex = Math.min(fromIndex + size, items.size());
        List<T> slice = items.subList(fromIndex, toIndex);
        return new PageImpl<>(slice, PageRequest.of(page, size), items.size());
    }
}
