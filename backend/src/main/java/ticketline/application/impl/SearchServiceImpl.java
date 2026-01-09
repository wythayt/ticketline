package ticketline.application.impl;

import ticketline.api.dto.EventDto;
import ticketline.api.dto.search.*;
import ticketline.api.mapper.EventMapper;
import ticketline.api.mapper.SearchMapper;
import ticketline.application.SearchService;
import ticketline.domain.model.Event;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

public class SearchServiceImpl implements SearchService {


    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatmapSeatJpaRepository seatmapSeatRepository;
    private final SeatmapSectorJpaRepository seatmapSectorRepository;
    private final EventMapper eventMapper;
    private final SearchMapper searchMapper;

    public SearchServiceImpl(EventRepository eventRepository, PerformanceRepository performanceRepository, SeatmapSeatJpaRepository seatmapSeatRepository, SeatmapSectorJpaRepository seatmapSectorRepository, EventMapper eventMapper, SearchMapper searchMapper) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.seatmapSeatRepository = seatmapSeatRepository;
        this.seatmapSectorRepository = seatmapSectorRepository;
        this.eventMapper = eventMapper;
        this.searchMapper = searchMapper;
    }


    @Override
    public List<OrganizationResultDto> searchOrganizations(String query) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<EventDto> getEventsByOrganization(String organizationName) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<LocationResultDto> searchLocations(String city, String venue) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<PerformanceResultDto> getPerformancesByLocation(String city, String venue) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<EventDto> searchEvents(EventSearchDto criteria) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<PerformanceResultDto> getPerformancesByEvent(Long eventId) {
        if (eventId == null) {
            throw new IllegalArgumentException("eventId must not be null");
        }

        return performanceRepository.findByEvent_EventId(eventId).stream()
            .map(eventMapper::performanceToDto)        // Performance → PerformanceDto
            .map(searchMapper::performanceDtoToResultDto) // PerformanceDto → PerformanceResultDto
            .toList();
    }


    @Override
    public List<PerformanceResultDto> searchPerformances(PerformanceSearchDto criteria) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<PerformanceResultDto> filterPerformancesByPrice(Double minPrice, Double maxPrice) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<EventDto> filterEventsByCategory(EventCategory category) {
        List<Event> events = (category == null)
            ? eventRepository.findAll()
            : eventRepository.findByCategory(category);

        return events.stream()
            .map(eventMapper::eventToDto)
            .toList();
    }
}
