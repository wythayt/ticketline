package ticketline.application.impl;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.api.mapper.EventMapper;
import ticketline.application.CartService;
import ticketline.application.EventService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.VenueType;

import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ticketline.infrastructure.storage.ImageStorage;

import java.io.IOException;
import java.lang.invoke.MethodHandles;

@Service
@Validated
public class EventServiceImpl implements EventService {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final EventMapper eventMapper;
    private final CartService cartService;
    private final SeatmapSectorJpaRepository seatmapSectorJpaRepository;
    private final SeatmapSeatJpaRepository seatmapSeatJpaRepository;
    private final VenueSeatRepository venueSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final ImageStorage imageStorage;
    private final VenueLayoutRepository venueLayoutRepository;

    public EventServiceImpl(EventRepository eventRepository, PerformanceRepository performanceRepository, EventMapper eventMapper, CartService cartService, SeatmapSectorJpaRepository seatmapSectorJpaRepository, SeatmapSeatJpaRepository seatmapSeatJpaRepository, VenueSeatRepository venueSeatRepository, VenueSectorRepository venueSectorRepository, ImageStorage imageStorage, VenueLayoutRepository venueLayoutRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.eventMapper = eventMapper;
        this.cartService = cartService;
        this.seatmapSectorJpaRepository = seatmapSectorJpaRepository;
        this.seatmapSeatJpaRepository = seatmapSeatJpaRepository;
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.imageStorage = imageStorage;
        this.venueLayoutRepository = venueLayoutRepository;
    }

    @Override
    public Stream<EventDto> getAllEvents() {
        LOG.debug("getAllEvents called");
        return eventRepository.findAll().stream().map(eventMapper :: eventToDto);
    }

    @Override
    public Stream<EventDto> getTop10Events() {
        LOG.debug("getTop10Events called");
        return eventRepository.findTop10ByOrderByPopularityScoreDesc().stream().map(eventMapper :: eventToDto);
    }

    @Override
    public long createEvent(EventCreationDto eventDto, MultipartFile image) {
        String imagePath = null;
        if (image != null && !image.isEmpty()) {
            try {
                imagePath = imageStorage.saveNewsImage(
                    image.getOriginalFilename(),
                    image.getBytes(),
                    image.getContentType()
                );
            } catch (IOException ex) {
                throw new RuntimeException("Failed to read image bytes", ex);
            }
        }

        Event event = eventMapper.eventCreationDtoToEvent(eventDto, imagePath);
        Event saved = eventRepository.save(event);
        return saved.getEventId();
    }

    @Override
    public long createPerformance(PerformanceCreationDto performanceCreationDto) {
        Performance performance = eventMapper.performanceCreationDtoToPerformance(performanceCreationDto);
        Performance saved = performanceRepository.save(performance);
        return saved.getPerformanceId();
    }

    @Override
    public void createStandingVenue(long performanceId, double price, int capacity) {
        Performance performance = performanceRepository.findById(performanceId).orElseThrow(NotFoundException::new);
        performance.setStandingAvailability(capacity);
        performance.setStandingPrice(price);

        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.STANDING);
        performance.setVenueLayout(venueLayout);

        venueLayoutRepository.save(venueLayout);
        performanceRepository.save(performance);
    }

    @Override
    public void createSeatedVenue(long performanceId, double[] prices) {
        Performance performance = performanceRepository.findById(performanceId).orElseThrow(NotFoundException::new);
        if (prices == null || prices.length != 5) {
            throw new IllegalArgumentException("prices must contain exactly 5 elements");
        }
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.SEATED);
        performance.setVenueLayout(venueLayout);

        venueLayoutRepository.save(venueLayout);
        performanceRepository.save(performance);

        int rows = 10;
        int seats = 10;

        for (int r = 1; r <= rows; r++) {
            int priceIndex = (r - 1) / 2;
            double rowPrice = prices[priceIndex];
            for (int s = 1; s <= seats; s++) {
                VenueSeat seat = new VenueSeat();
                seat.setLayout(venueLayout);
                seat.setRow(r);
                seat.setSeatNumber(s);
                seat.setCategory("REGULAR");
                venueSeatRepository.save(seat);

                PerformanceSeat ps = new PerformanceSeat();
                ps.setPerformance(performance);
                ps.setSeat(seat);
                ps.setBooked(false);
                ps.setPrice(rowPrice);
                seatmapSeatJpaRepository.save(ps);
            }
        }


    }

    @Override
    public void createSectorVenue(long performanceId, int[] capacities, double[] prices) {
        Performance performance = performanceRepository.findById(performanceId).orElseThrow(NotFoundException::new);
        if (capacities == null || capacities.length != 12) {
            throw new IllegalArgumentException("capacities must contain exactly 12 elements");
        }
        if (prices == null || prices.length != 12) {
            throw new IllegalArgumentException("prices must contain exactly 12 elements");
        }
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.SECTOR);
        performance.setVenueLayout(venueLayout);

        venueLayoutRepository.save(venueLayout);
        performanceRepository.save(performance);

        List<String> sectorNames = List.of(
            "A", "B", "C", "D", "E",
            "F", "G", "H", "I", "J",
            "K", "L"
        );

        for (int i = 0; i < sectorNames.size(); i++) {
            String name = sectorNames.get(i);

            VenueSector sector = new VenueSector();
            sector.setLayout(venueLayout);
            sector.setName(name);
            sector.setCategory(name.equals("K") ? "FAN_ZONE" : "STANDARD");
            sector.setCapacity(capacities[i]);
            venueSectorRepository.save(sector);

            PerformanceSector performanceSector = new PerformanceSector();
            performanceSector.setPerformance(performance);
            performanceSector.setSector(sector);
            performanceSector.setAvailable(sector.getCapacity());
            performanceSector.setPrice(prices[i]);
            seatmapSectorJpaRepository.save(performanceSector);
        }
    }

    @Override
    public EventDto getEventById(long id) {
        LOG.debug("getEventById called with id={}", id);
        Event event = eventRepository.findByEventId(id);
        if (event == null) {
            LOG.warn("Event not found: id={}", id);
            throw new NotFoundException("Event with id " + id + " not found.");
        }
        EventDto dto = eventMapper.eventToDto(event);
        LOG.debug("getEventById returning EventDto for id={}", id);
        return dto;
    }

    @Transactional
    @Override
    public void reserveTickets(long userId, long performanceId, int quantity) {
        LOG.debug("reserveTickets called userId={}, perfId={}, quantity={}", userId, performanceId, quantity);

        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        if (performance.getVenueLayout() == null) {
            throw new IllegalStateException("Venue layout not set for performance " + performanceId);
        }
        VenueType type = performance.getVenueLayout().getType();

        // --- SEATED vorbidden ---
        if (type == VenueType.SEATED) {
            throw new IllegalArgumentException("SEATED events require seatIds. Quantity cannot be used.");
        }

        // --- SECTOR ---
        if (type == VenueType.SECTOR) {
            List<PerformanceSector> sectors =
                seatmapSectorJpaRepository.findSectorsByPerformance(performanceId);

            PerformanceSector chosen = sectors.stream()
                .filter(s -> s.getAvailable() >= quantity)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No sector has enough available tickets."));

            chosen.setAvailable(chosen.getAvailable() - quantity);
            seatmapSectorJpaRepository.save(chosen);

            // Temporal — without sectorId
            cartService.addSectorToCart(userId, performanceId, chosen.getId(), quantity);

            LOG.info("Reserved {} sector tickets in performance {}", quantity, performanceId);
            return;
        }

        // --- STANDING ---
        if (type == VenueType.STANDING) {
            int available = performance.getStandingAvailability() == null ? 0 : performance.getStandingAvailability();
            if (available < quantity) {
                throw new IllegalArgumentException("Not enough standing tickets available.");
            }

            performance.setStandingAvailability(available - quantity);
            performanceRepository.save(performance);

            // Temporal — without standing info
            cartService.addStandingToCart(userId, performanceId, quantity);

            LOG.info("Reserved {} standing tickets in performance {}", quantity, performanceId);
        }
    }

    @Override
    public void setPopularityScore(Event event, int score) {
        event.setPopularityScore(score);
        eventRepository.save(event);
        LOG.debug("setPopularityScore set score={} for eventId={}", score, event.getEventId());
    }

    @Override
    @Transactional
    public List<PerformanceDto> getAllPerformancesByEventId(long eventId) {
        LOG.debug("getAllPerformancesByEventId called with eventId={}", eventId);
        Event event = eventRepository.findByEventId(eventId);
        if (event == null) {
            LOG.warn("Event not found for eventId={}", eventId);
            throw new NotFoundException("Event with id " + eventId + " not found.");
        }

        List<PerformanceDto> result = event.getPerformances()
            .stream()
            .map(eventMapper::performanceToDto)
            .toList();

        LOG.debug("getAllPerformancesByEventId returning {} performances for eventId={}", result.size(), eventId);

        return result;
    }

    @Override
    public PerformanceDto getPerformanceById(long performanceId) {
        LOG.debug("getPerformanceById called with performanceId={}", performanceId);
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            LOG.warn("Performance not found: id={}", performanceId);
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        PerformanceDto dto = eventMapper.performanceToDto(performance);
        LOG.debug("getPerformanceById returning PerformanceDto for performanceId={}", performanceId);
        return dto;
    }
}
