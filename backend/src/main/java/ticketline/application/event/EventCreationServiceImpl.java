package ticketline.application.event;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.mapper.EventMapper;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.storage.ImageStorage;

import java.io.IOException;
import java.util.List;

@Service
@Validated
public class EventCreationServiceImpl implements EventCreationService {
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final EventMapper eventMapper;
    private final EventCreationValidator eventCreationValidator;
    private final SeatmapSectorJpaRepository seatmapSectorJpaRepository;
    private final SeatmapSeatJpaRepository seatmapSeatJpaRepository;
    private final VenueSeatRepository venueSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final ImageStorage imageStorage;
    private final VenueLayoutRepository venueLayoutRepository;

    public EventCreationServiceImpl(EventRepository eventRepository,
                                    PerformanceRepository performanceRepository,
                                    EventMapper eventMapper,
                                    EventCreationValidator eventCreationValidator,
                                    SeatmapSectorJpaRepository seatmapSectorJpaRepository,
                                    SeatmapSeatJpaRepository seatmapSeatJpaRepository,
                                    VenueSeatRepository venueSeatRepository,
                                    VenueSectorRepository venueSectorRepository,
                                    ImageStorage imageStorage,
                                    VenueLayoutRepository venueLayoutRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.eventMapper = eventMapper;
        this.eventCreationValidator = eventCreationValidator;
        this.seatmapSectorJpaRepository = seatmapSectorJpaRepository;
        this.seatmapSeatJpaRepository = seatmapSeatJpaRepository;
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.imageStorage = imageStorage;
        this.venueLayoutRepository = venueLayoutRepository;
    }

    @Override
    public long createEvent(EventCreationDto eventDto, MultipartFile image) {
        eventCreationValidator.validateEventCreation(eventDto);
        eventCreationValidator.validateEventImage(image);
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
        eventCreationValidator.validatePerformanceCreation(performanceCreationDto);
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

        // Mirror fake data behavior: create a standing sector + performance sector
        VenueSector sector = new VenueSector();
        sector.setLayout(venueLayout);
        sector.setName("Standing Area");
        sector.setCapacity(capacity);
        sector.setCategory("GENERAL");
        venueSectorRepository.save(sector);

        PerformanceSector performanceSector = new PerformanceSector();
        performanceSector.setPerformance(performance);
        performanceSector.setSector(sector);
        performanceSector.setAvailable(capacity);
        performanceSector.setPrice(price);
        seatmapSectorJpaRepository.save(performanceSector);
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
    public List<String> getAllEventTitles() {
        return eventRepository.findAllEventTitles();
    }
}
