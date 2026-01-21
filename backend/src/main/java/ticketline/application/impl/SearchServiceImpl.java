package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.api.dto.search.*;
import ticketline.api.mapper.EventMapper;
import ticketline.api.mapper.SearchMapper;
import ticketline.application.SearchService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

@Service
public class SearchServiceImpl implements SearchService {


    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatmapSeatJpaRepository seatmapSeatRepository;
    private final SeatmapSectorJpaRepository seatmapSectorRepository;
    private final EventMapper eventMapper;
    private final SearchMapper searchMapper;
    private final SearchPricingRepository searchPricingRepository;

    public SearchServiceImpl(EventRepository eventRepository, PerformanceRepository performanceRepository, SeatmapSeatJpaRepository seatmapSeatRepository, SeatmapSectorJpaRepository seatmapSectorRepository, EventMapper eventMapper, SearchMapper searchMapper, SearchPricingRepository searchPricingRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.seatmapSeatRepository = seatmapSeatRepository;
        this.seatmapSectorRepository = seatmapSectorRepository;
        this.eventMapper = eventMapper;
        this.searchMapper = searchMapper;
        this.searchPricingRepository = searchPricingRepository;
    }


    @Override
    public List<OrganizationResultDto> searchOrganizations(String query) {
        List<String> orgNames = (query == null || query.isBlank())
            ? eventRepository.findDistinctOrganizationNames()
            : eventRepository.findDistinctOrganizationNamesByQuery(query);

        return orgNames.stream()
            .map(OrganizationResultDto::new)
            .toList();
    }

    @Override
    public List<EventDto> getEventsByOrganization(String organizationName) {
        if (organizationName == null || organizationName.isBlank()) {
            throw new IllegalArgumentException("organizationName must not be null or blank");
        }

        return eventRepository.findByOrganizationNameIgnoreCase(organizationName).stream()
            .map(eventMapper::eventToDto)
            .toList();
    }

    @Override
    public List<LocationResultDto> searchLocations(String city, String venue) {

        boolean cityBlank = (city == null || city.isBlank());
        boolean venueBlank = (venue == null || venue.isBlank());

        List<Object[]> rows;

        if (cityBlank && venueBlank) {
            rows = performanceRepository.findDistinctLocations();
        } else {
            String cityQuery = cityBlank ? "" : city;
            String venueQuery = venueBlank ? "" : venue;
            rows = performanceRepository.findDistinctLocationsByCityAndVenue(cityQuery, venueQuery);
        }

        return rows.stream()
            .map(r -> new LocationResultDto((String) r[0], (String) r[1]))
            .toList();
    }


    @Override
    public List<PerformanceResultDto> getPerformancesByLocation(String city, String venue) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("city must not be null or blank");
        }
        if (venue == null || venue.isBlank()) {
            throw new IllegalArgumentException("venue must not be null or blank");
        }

        return performanceRepository.findByCityIgnoreCaseAndVenueIgnoreCase(city, venue).stream()
            .map(eventMapper::performanceToDto)
            .map(searchMapper::performanceDtoToResultDto)
            .toList();
    }


    @Override
    public List<EventSearchResultDto> searchEvents(EventSearchDto criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("criteria must not be null");
        }

        String query = normalize(criteria.getQuery());
        String name = normalize(criteria.getName());
        String keyword = normalize(criteria.getKeyword());
        EventCategory category = criteria.getCategory();

        Integer targetDuration = criteria.getDurationMinutes();
        int tolerance = (criteria.getDurationToleranceMinutes() == null)
            ? 0
            : criteria.getDurationToleranceMinutes();

        List<Event> filteredEvents = eventRepository.findAll().stream()
            .filter(e -> category == null || category.equals(e.getCategory()))
            .filter(e -> name == null || containsIgnoreCase(e.getTitle(), name))
            .filter(e -> keyword == null || containsIgnoreCase(e.getDescription(), keyword))
            .filter(e -> query == null || matchesEventQuery(e, query))
            .filter(e -> targetDuration == null
                || durationWithinTolerance(e.getDuration(), targetDuration, tolerance))
            .toList();

        List<Long> eventIds = filteredEvents.stream()
            .map(Event::getEventId)
            .toList();

        // min fromPrice in each eventId
        Map<Long, Double> minPriceByEventId =
            eventIds.isEmpty()
                ? Map.of()
                : searchPricingRepository.findMinPriceByEventIds(eventIds);


        return filteredEvents.stream()
            .map(event -> {
                EventSearchResultDto dto =
                    searchMapper.eventToSearchResultDto(event);

                dto.setFromPrice(minPriceByEventId.get(event.getEventId())); // может быть null — ок
                return dto;
            })
            .toList();
    }


    private String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private boolean containsIgnoreCase(String source, String part) {
        if (part == null) return true;
        if (source == null) return false;
        return source.toLowerCase().contains(part.toLowerCase());
    }

    private boolean matchesEventQuery(Event e, String q) {
        return containsIgnoreCase(e.getTitle(), q)
            || containsIgnoreCase(e.getDescription(), q)
            || containsIgnoreCase(e.getOrganizationName(), q);
    }

    private boolean durationWithinTolerance(Integer duration, int target, int tol) {
        if (duration == null) return false;
        return duration >= (target - tol) && duration <= (target + tol);
    }


    private boolean dateWithinTolerance(LocalDate value, LocalDate target, int tolDays) {
        if (value == null) return false;
        LocalDate min = target.minusDays(tolDays);
        LocalDate max = target.plusDays(tolDays);
        return (!value.isBefore(min)) && (!value.isAfter(max));
    }

    private boolean timeWithinTolerance(LocalTime value, LocalTime target, int tolMinutes) {
        if (value == null) return false;
        int v = value.toSecondOfDay();
        int min = target.minusMinutes(tolMinutes).toSecondOfDay();
        int max = target.plusMinutes(tolMinutes).toSecondOfDay();
        return v >= min && v <= max;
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
        if (criteria == null) {
            throw new IllegalArgumentException("criteria must not be null");
        }

        String query = normalize(criteria.getQuery());
        String city = normalize(criteria.getCity());
        String venue = normalize(criteria.getVenue());
        String eventName = normalize(criteria.getEventName());

        LocalDate date = criteria.getDate();
        int dateTol = (criteria.getDateToleranceDays() == null) ? 0 : criteria.getDateToleranceDays();

        LocalTime time = criteria.getTime();
        int timeTol = (criteria.getTimeToleranceMinutes() == null) ? 0 : criteria.getTimeToleranceMinutes();

        Double minPrice = criteria.getMinPrice();
        Double maxPrice = criteria.getMaxPrice();

        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("minPrice must be <= maxPrice");
        }

        return performanceRepository.findAll().stream()
            .filter(p -> city == null || containsIgnoreCase(p.getCity(), city))
            .filter(p -> venue == null || containsIgnoreCase(p.getVenue(), venue))
            .filter(p -> eventName == null || (p.getEvent() != null && containsIgnoreCase(p.getEvent().getTitle(), eventName)))
            .filter(p -> query == null || matchesPerformanceQuery(p, query))
            .filter(p -> date == null || dateWithinTolerance(p.getDate(), date, dateTol))
            .filter(p -> time == null || timeWithinTolerance(p.getTime(), time, timeTol))
            //price filter (uses same computation as filterPerformancesByPrice)
            .map(p -> {
                if (minPrice == null && maxPrice == null) {
                    return buildPerformanceResultDtoWithoutPrice(p); // или с price, как хочешь
                }

                PriceInfo info = computePriceInfo(p);
                if (info == null || !inPriceRange(info.fromPrice(), minPrice, maxPrice)) {
                    return null;
                }

                PerformanceDto base = eventMapper.performanceToDto(p);
                PerformanceResultDto dto = searchMapper.performanceDtoToResultDto(base);

                dto.setEventName(p.getEvent() != null ? p.getEvent().getTitle() : null);
                dto.setVenueType(info.venueType());
                dto.setFromPrice(info.fromPrice());
                dto.setAvailability(info.availability());

                return dto;
            })
            .filter(x -> x != null)
            .toList();
    }

    private PerformanceResultDto buildPerformanceResultDtoWithoutPrice(Performance p) {
        PerformanceDto base = eventMapper.performanceToDto(p);
        PerformanceResultDto dto = searchMapper.performanceDtoToResultDto(base);

        dto.setEventName(p.getEvent() != null ? p.getEvent().getTitle() : null);
        dto.setVenueType(p.getVenueLayout() != null ? p.getVenueLayout().getType() : null);
        // fromPrice/availability остаются null
        return dto;
    }


    private boolean matchesPerformanceQuery(Performance p, String q) {
        if (containsIgnoreCase(p.getCity(), q)) return true;
        if (containsIgnoreCase(p.getVenue(), q)) return true;
        if (p.getEvent() != null) {
            if (containsIgnoreCase(p.getEvent().getTitle(), q)) return true;
            if (containsIgnoreCase(p.getEvent().getOrganizationName(), q)) return true;
        }
        return false;
    }

    @Override
    public List<PerformanceResultDto> filterPerformancesByPrice(Double minPrice, Double maxPrice) {
        List<Performance> perfs = performanceRepository.findAll();
        if (perfs == null || perfs.isEmpty()) {
            return List.of();
        }

        return perfs.stream()
            .map(p -> {
                if (p == null) return null;

                VenueType vt = (p.getVenueLayout() != null) ? p.getVenueLayout().getType() : null;

                Double fromPrice = null;
                Integer availability = null;

                // ---- compute price + availability depending on venue type ----
                if (vt == VenueType.SECTOR) {
                    // exactly what your test expects
                    fromPrice = seatmapSectorRepository.findMinAvailableSectorPrice(p.getPerformanceId());
                    Long sumAvail = seatmapSectorRepository.sumAvailableInSectors(p.getPerformanceId());
                    availability = (sumAvail == null) ? null : Math.toIntExact(sumAvail);

                } else if (vt == VenueType.SEATED) {
                    // adapt to your existing repo methods if you have them
                    // (names may differ in your project)
                    fromPrice = seatmapSeatRepository.findMinAvailableSeatPrice(p.getPerformanceId());
                    Long freeSeats = seatmapSeatRepository.countAvailableSeats(p.getPerformanceId());
                    availability = (freeSeats == null) ? null : Math.toIntExact(freeSeats);

                } else if (vt == VenueType.STANDING) {
                    // standing values are on Performance
                    fromPrice = p.getStandingPrice();
                    availability = p.getStandingAvailability();
                }

                // if no price -> cannot be in price-filter results
                if (fromPrice == null) return null;

                // ---- apply filter on computed fromPrice ----
                if (minPrice != null && fromPrice < minPrice) return null;
                if (maxPrice != null && fromPrice > maxPrice) return null;

                // map base fields using your existing mappers (like the test stubs)
                PerformanceDto pd = eventMapper.performanceToDto(p);
                PerformanceResultDto rd = searchMapper.performanceDtoToResultDto(pd);

                // enrich fields that are not in PerformanceDto
                rd.setFromPrice(fromPrice);
                rd.setAvailability(availability);
                rd.setVenueType(vt);
                rd.setEventName(p.getEvent() != null ? p.getEvent().getTitle() : null);

                return rd;
            })
            .filter(Objects::nonNull)
            .toList();
    }


    private boolean inPriceRange(Double fromPrice, Double min, Double max) {
        if (fromPrice == null) return false;
        if (min != null && fromPrice < min) return false;
        if (max != null && fromPrice > max) return false;
        return true;
    }

    private PerformanceResultDto enrichWithPriceAndAvailability(Performance p, Double minPrice, Double maxPrice) {

        VenueType type = (p.getVenueLayout() != null) ? p.getVenueLayout().getType() : null;

        Double fromPrice = null;
        Integer availability = null;

        if (type == VenueType.STANDING) {
            fromPrice = p.getStandingPrice();
            availability = p.getStandingAvailability();
        } else if (type == VenueType.SEATED) {
            fromPrice = seatmapSeatRepository.findMinAvailableSeatPrice(p.getPerformanceId());
            Long count = seatmapSeatRepository.countAvailableSeats(p.getPerformanceId());
            availability = (count == null) ? 0 : count.intValue();
        } else if (type == VenueType.SECTOR) {
            fromPrice = seatmapSectorRepository.findMinAvailableSectorPrice(p.getPerformanceId());
            Long sum = seatmapSectorRepository.sumAvailableInSectors(p.getPerformanceId());
            availability = (sum == null) ? 0 : sum.intValue();
        }

        // If there is no affordable price, we exclude it (there are no available tickets)
        if (fromPrice == null) {
            return null;
        }

        if (minPrice != null && fromPrice < minPrice) return null;
        if (maxPrice != null && fromPrice > maxPrice) return null;


        PerformanceDto base = eventMapper.performanceToDto(p);
        PerformanceResultDto result = searchMapper.performanceDtoToResultDto(base);

        // enrich
        result.setEventName(p.getEvent() != null ? p.getEvent().getTitle() : null);
        result.setVenueType(type);
        result.setFromPrice(fromPrice);
        result.setAvailability(availability);

        return result;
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

    private PriceInfo computePriceInfo(Performance p) {
        VenueType type = (p.getVenueLayout() != null) ? p.getVenueLayout().getType() : null;

        if (type == VenueType.STANDING) {
            Double price = p.getStandingPrice();
            Integer avail = p.getStandingAvailability();
            return (price == null) ? null : new PriceInfo(price, avail, type);
        }

        if (type == VenueType.SEATED) {
            Double price = seatmapSeatRepository.findMinAvailableSeatPrice(p.getPerformanceId());
            Long count = seatmapSeatRepository.countAvailableSeats(p.getPerformanceId());
            if (price == null) return null;
            return new PriceInfo(price, count == null ? 0 : count.intValue(), type);
        }

        if (type == VenueType.SECTOR) {
            Double price = seatmapSectorRepository.findMinAvailableSectorPrice(p.getPerformanceId());
            Long sum = seatmapSectorRepository.sumAvailableInSectors(p.getPerformanceId());
            if (price == null) return null;
            return new PriceInfo(price, sum == null ? 0 : sum.intValue(), type);
        }

        return null;
    }

    @Override
    public List<PerformanceResultDto> performancesByEventIds(PerformancesByEventIdsRequest req) {
        if (req.getEventIds() == null || req.getEventIds().isEmpty()) {
            return List.of();
        }

        LocalDate date = (req.getDate() == null || req.getDate().isBlank())
            ? null : LocalDate.parse(req.getDate());

        LocalTime time = (req.getTime() == null || req.getTime().isBlank())
            ? null : LocalTime.parse(req.getTime());

        String city = blankToNull(req.getCity());
        String venue = blankToNull(req.getVenue());

        // Variant B/B+: НЕ передаём min/max в репо (оно фильтрует по standingPrice)
        List<Performance> perfs = performanceRepository.findByEventIdsWithFilters(
            req.getEventIds(),
            date,
            time,
            city,
            venue,
            null,
            null
        );

        if (perfs.isEmpty()) {
            return List.of();
        }

        List<Long> perfIds = perfs.stream()
            .map(Performance::getPerformanceId)
            .toList();

        Map<Long, Double> minPriceByPerfId = searchPricingRepository.findMinPriceByPerformanceIds(perfIds);

        return perfs.stream().map(p -> {
            PerformanceResultDto dto = new PerformanceResultDto();
            dto.setPerformanceId(p.getPerformanceId());
            dto.setEventName(p.getEvent().getTitle());
            dto.setDate(p.getDate());
            dto.setTime(p.getTime());
            dto.setCity(p.getCity());
            dto.setVenue(p.getVenue());
            dto.setVenueType(p.getVenueLayout() != null ? p.getVenueLayout().getType() : null);

            dto.setFromPrice(minPriceByPerfId.get(p.getPerformanceId()));
            dto.setAvailability(p.getStandingAvailability()); // оставляем как было

            return dto;
        }).toList();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

}
