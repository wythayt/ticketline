package ticketline.infrastructure.datagenerator;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Sort;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.VenueType;

import java.util.List;
import java.util.Random;

@Component
public class MainDataGenerator implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final VenueLayoutRepository venueLayoutRepository;
    private final VenueSeatRepository venueSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;
    private final Faker faker = new Faker();
    private final Random random = new Random();

    private final List<String> images = List.of(
        "/media/1.jpg",
        "/media/2.jpg",
        "/media/3.jpg",
        "/media/4.jpg",
        "/media/5.jpg",
        "/media/6.jpg",
        "/media/7.jpg",
        "/media/8.jpg",
        "/media/9.jpg",
        "/media/10.jpg",
        "/media/11.jpg",
        "/media/12.jpg",
        "/media/13.jpg",
        "/media/14.jpg",
        "/media/15.jpg",
        "/media/16.jpg",
        "/media/17.jpg",
        "/media/18.jpg",
        "/media/19.jpg",
        "/media/20.jpg",
        "/media/21.jpg",
        "/media/22.jpg",
        "/media/23.jpg",
        "/media/24.jpg",
        "/media/25.jpg",
        "/media/26.jpg",
        "/media/27.jpg",
        "/media/28.jpg",
        "/media/29.jpg"
    );

    public MainDataGenerator(EventRepository eventRepository,
                             PerformanceRepository performanceRepository,
                             UserRepository userRepository,
                             CartService cartService,
                             CheckoutService checkoutService,
                             VenueLayoutRepository venueLayoutRepository,
                             VenueSeatRepository venueSeatRepository,
                             VenueSectorRepository venueSectorRepository,
                             SeatmapSeatJpaRepository performanceSeatRepository,
                             SeatmapSectorJpaRepository performanceSectorRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.checkoutService = checkoutService;
        this.venueLayoutRepository = venueLayoutRepository;
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.performanceSeatRepository = performanceSeatRepository;
        this.performanceSectorRepository = performanceSectorRepository;
    }

    private void setEventsAndPerformances() {
        List<Event> events = eventRepository.findAll(Sort.by("eventId"));
        if (events.isEmpty()) {
            return;
        }
        if (events.get(0).getImage() != null && events.get(events.size() - 1).getImage() != null) {
            return;
        }

        for (Event event : events) {
            event.setImage(images.get(random.nextInt(images.size())));
        }

        eventRepository.saveAll(events);

        List<Performance> performances = performanceRepository.findAll(Sort.by("performanceId"));
        if (performances.isEmpty()) {
            return;
        }

        int perfIndex = 0;
        for (Event event : events) {
            for (int i = 0; i < 4 && perfIndex < performances.size(); i++) {
                Performance performance = performances.get(perfIndex++);
                performance.setEvent(event);
            }
        }

        performanceRepository.saveAll(performances);
    }

    private void setSeatmapsForPerformances() {
        List<Performance> performances = performanceRepository.findAll(Sort.by("performanceId"));
        if (performances.isEmpty()) {
            return;
        }

        List<String> sectorNames = List.of(
            "A", "B", "C", "D", "E",
            "F", "G", "H", "I", "J",
            "K", "L"
        );

        for (Performance perf : performances) {
            if (perf.getVenueLayout() != null) {
                continue;
            }
            if (!performanceSeatRepository.findSeatsByPerformance(perf.getPerformanceId()).isEmpty()) {
                continue;
            }
            if (!performanceSectorRepository.findSectorsByPerformance(perf.getPerformanceId()).isEmpty()) {
                continue;
            }
            if (perf.getStandingAvailability() != null) {
                continue;
            }

            VenueLayout layout = new VenueLayout();
            VenueType type = VenueType.values()[random.nextInt(VenueType.values().length)];
            layout.setType(type);
            venueLayoutRepository.save(layout);

            perf.setVenueLayout(layout);
            performanceRepository.save(perf);

            if (type == VenueType.SEATED) {
                int rows = 10 + random.nextInt(5);
                int seats = 12 + random.nextInt(6);

                for (int r = 1; r <= rows; r++) {
                    for (int s = 1; s <= seats; s++) {
                        VenueSeat seat = new VenueSeat();
                        seat.setLayout(layout);
                        seat.setRow(r);
                        seat.setSeatNumber(s);
                        seat.setCategory("REGULAR");
                        venueSeatRepository.save(seat);

                        PerformanceSeat ps = new PerformanceSeat();
                        ps.setPerformance(perf);
                        ps.setSeat(seat);
                        ps.setBooked(false);
                        ps.setPrice(faker.number().randomDouble(2, 20, 120));
                        performanceSeatRepository.save(ps);
                    }
                }
            }

            if (type == VenueType.SECTOR) {
                for (String name : sectorNames) {
                    VenueSector sec = new VenueSector();
                    sec.setLayout(layout);
                    sec.setName(name);

                    if (name.equals("K")) {
                        sec.setCategory("FAN_ZONE");
                        sec.setCapacity(800);
                    } else {
                        sec.setCategory("STANDARD");
                        sec.setCapacity(150);
                    }

                    venueSectorRepository.save(sec);

                    PerformanceSector ps = new PerformanceSector();
                    ps.setPerformance(perf);
                    ps.setSector(sec);
                    ps.setAvailable(sec.getCapacity());

                    if (name.equals("K")) {
                        ps.setPrice(faker.number().randomDouble(2, 20, 60));
                    } else {
                        ps.setPrice(faker.number().randomDouble(2, 50, 120));
                    }

                    performanceSectorRepository.save(ps);
                }
            }

            if (type == VenueType.STANDING) {
                int capacity = 500 + random.nextInt(800);
                double price = faker.number().randomDouble(2, 20, 90);

                perf.setStandingAvailability(capacity);
                perf.setStandingPrice(price);
                performanceRepository.save(perf);

                VenueSector sector = new VenueSector();
                sector.setLayout(layout);
                sector.setName("Standing Area");
                sector.setCapacity(capacity);
                sector.setCategory("GENERAL");
                venueSectorRepository.save(sector);

                PerformanceSector ps = new PerformanceSector();
                ps.setPerformance(perf);
                ps.setSector(sector);
                ps.setAvailable(capacity);
                ps.setPrice(price);
                performanceSectorRepository.save(ps);
            }
        }
    }

    private void generateRandomPurchases() {
        List<User> users = userRepository.findAll(Sort.by("id"));
        if (users.isEmpty()) {
            return;
        }

        List<User> customers = users.stream()
            .filter(user -> "CUSTOMER".equalsIgnoreCase(user.getRole()))
            .filter(user -> !user.isLocked())
            .filter(user -> !user.isActivationPending())
            .toList();

        if (customers.isEmpty()) {
            return;
        }

        List<Performance> performances = performanceRepository.findAll(Sort.by("performanceId"));
        if (performances.isEmpty()) {
            return;
        }

        for (int i = 0; i < 1000; i++) {
            User user = customers.get(random.nextInt(customers.size()));
            Performance performance = performances.get(random.nextInt(performances.size()));
            if (performance.getVenueLayout() == null) {
                continue;
            }

            Long openCheckoutId = checkoutService.getOpenCartCheckoutId(user.getId());
            if (openCheckoutId != null) {
                checkoutService.cancel(openCheckoutId, user.getId());
            }

            cartService.deleteAllTickets(user.getId());
            cartService.deleteAllMerch(user.getId());
            cartService.clearRewardPointsDiscount(user.getId());

            boolean addedToCart = false;
            VenueType type = performance.getVenueLayout().getType();

            if (type == VenueType.SEATED) {
                var availableSeats = performanceSeatRepository.findSeatsByPerformance(performance.getPerformanceId())
                    .stream()
                    .filter(seat -> !seat.isBooked())
                    .toList();
                if (!availableSeats.isEmpty()) {
                    long seatId = availableSeats.get(random.nextInt(availableSeats.size())).getPerformanceSeatId();
                    cartService.addSeatsToCart(user.getId(), performance.getPerformanceId(), List.of(seatId));
                    addedToCart = true;
                }
            } else if (type == VenueType.SECTOR) {
                var availableSectors = performanceSectorRepository.findSectorsByPerformance(performance.getPerformanceId())
                    .stream()
                    .filter(sector -> sector.getAvailable() > 0)
                    .toList();
                if (!availableSectors.isEmpty()) {
                    long sectorId = availableSectors.get(random.nextInt(availableSectors.size())).getSector().getSectorId();
                    cartService.addSectorToCart(user.getId(), performance.getPerformanceId(), sectorId, 1);
                    addedToCart = true;
                }
            } else if (type == VenueType.STANDING) {
                if (performance.getStandingAvailability() != null && performance.getStandingAvailability() > 0) {
                    cartService.addStandingToCart(user.getId(), performance.getPerformanceId(), 1);
                    addedToCart = true;
                }
            }

            if (!addedToCart) {
                continue;
            }

            long checkoutId = checkoutService.startCheckout(user.getId());
            checkoutService.pay(checkoutId, user.getId(), user.getEmail(), null, false);
        }
    }

    @Override
    public void run(String... args) throws Exception {
        List<Event> events = eventRepository.findAll(Sort.by("eventId"));
        if (!events.isEmpty()
            && events.get(0).getImage() != null
            && events.get(events.size() - 1).getImage() != null) {
            return;
        }

        setEventsAndPerformances();
        setSeatmapsForPerformances();
        generateRandomPurchases();
    }
}
