package ticketline.infrastructure.datagenerator;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;
import ticketline.domain.model.seatmap.VenueLayout;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Order(1)
@Component
@ConditionalOnProperty(name = "fake-data.enabled", havingValue = "true", matchIfMissing = true)
public class FakeEventAndPerformanceLoader implements CommandLineRunner {


    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final Faker faker = new Faker();
    private final Random random = new Random();

    private final VenueLayoutRepository venueLayoutRepository;
    private final VenueSeatRepository venueSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;


    private final Map<String, List<String>> venuesByCity = Map.of(
        "Brisbane", List.of("Brisbane Entertainment Centre", "Riverstage"),
        "Sydney", List.of("Sydney Opera House", "Qudos Bank Arena", "Hordern Pavilion"),
        "Melbourne", List.of("Rod Laver Arena", "Sidney Myer Music Bowl"),
        "London", List.of("Wembley Stadium", "O2 Arena", "Royal Albert Hall"),
        "New York", List.of("Madison Square Garden", "Barclays Center", "Radio City Music Hall"),
        "Los Angeles", List.of("Hollywood Bowl", "Main City Stage")
    );

    private final List<LocalTime> concertTimes = List.of(
        LocalTime.of(18, 0),
        LocalTime.of(19, 0),
        LocalTime.of(19, 30),
        LocalTime.of(20, 0),
        LocalTime.of(20, 30),
        LocalTime.of(21, 0)
    );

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
        "/media/10.jpg"
    );

    public FakeEventAndPerformanceLoader(EventRepository eventRepository, PerformanceRepository performanceRepository, VenueLayoutRepository venueLayoutRepository, VenueSeatRepository venueSeatRepository, VenueSectorRepository venueSectorRepository, SeatmapSeatJpaRepository performanceSeatRepository, SeatmapSectorJpaRepository performanceSectorRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.venueLayoutRepository = venueLayoutRepository;
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.performanceSeatRepository = performanceSeatRepository;
        this.performanceSectorRepository = performanceSectorRepository;
    }

    @Override
    public void run(String... args) {

        //off this class
        if(true)
            return;
        // We do NOT stop if DB already has data.
        // We only add missing events so each category has 3-5 events.
        EventCategory[] categories = EventCategory.values();
        int targetPerCategory = 4; // 3-5 -> choose 4 as default

        for (EventCategory cat : categories) {

            // get all existing events once and count in memory (no repo changes)
            List<Event> allExisting = eventRepository.findAll();
            long existingCount = allExisting.stream()
                .filter(e -> e.getCategory() == cat)
                .count();

            long missing = Math.max(0, targetPerCategory - existingCount);

            for (int i = 0; i < missing; i++) {

                Event event = new Event();
                event.setTitle(faker.artist().name() + " Live");
                event.setDescription(faker.lorem().sentence(20));
                event.setCategory(cat);
                event.setDuration(faker.number().numberBetween(60, 200));
                event.setOrganizationName(faker.company().name());
                event.setImage(images.get(random.nextInt(images.size())));
                eventRepository.save(event);

                int perfCount = random.nextInt(5) + 1;
                List<String> cities = new ArrayList<>(venuesByCity.keySet());

                for (int p = 0; p < perfCount; p++) {

                    String city = cities.get(random.nextInt(cities.size()));
                    List<String> venues = venuesByCity.get(city);
                    String venue = venues.get(random.nextInt(venues.size()));

                    Performance perf = new Performance();
                    perf.setEvent(event);
                    perf.setCity(city);
                    perf.setVenue(venue);
                    perf.setDate(LocalDate.now().plusDays(random.nextInt(300)));
                    perf.setTime(concertTimes.get(random.nextInt(concertTimes.size())));

                    // LAYOUT
                    VenueLayout layout = new VenueLayout();
                    VenueType type = VenueType.values()[random.nextInt(VenueType.values().length)];
                    layout.setType(type);
                    venueLayoutRepository.save(layout);

                    perf.setVenueLayout(layout);
                    performanceRepository.save(perf);

                    // SEATMAP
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

                        List<String> sectorNames = List.of(
                            "A", "B", "C", "D", "E",
                            "F", "G", "H", "I", "J",
                            "K", "L"
                        );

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
        }

    }

}
