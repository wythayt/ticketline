package ticketline.infrastructure.seed;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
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

@Component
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
        "Los Angeles", List.of("Hollywood Bowl", "Crypto.com Arena")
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

        if (eventRepository.count() > 0) {
            return;
        }

        List<Event> events = new ArrayList<>();
        EventCategory[] categories = EventCategory.values();

        List<String> cities = new ArrayList<>(venuesByCity.keySet());

        for (int i = 0; i < 20; i++) {

            Event event = new Event();
            event.setTitle(faker.artist().name() + " Live");
            event.setDescription(faker.lorem().sentence(15));
            event.setCategory(categories[random.nextInt(categories.length)]);
            event.setDuration(faker.number().numberBetween(30, 240));
            event.setOrganizationName(faker.company().name());
            event.setImage(images.get(random.nextInt(images.size())));

            eventRepository.save(event); // ← сохраняем сразу

            int countPerformances = random.nextInt(5) + 1;

            for (int p = 0; p < countPerformances; p++) {

                String city = cities.get(random.nextInt(cities.size()));
                List<String> venues = venuesByCity.get(city);
                String venue = venues.get(random.nextInt(venues.size()));

                Performance perf = new Performance();
                perf.setEvent(event);
                perf.setDate(LocalDate.now().plusDays(random.nextInt(365)));
                perf.setTime(concertTimes.get(random.nextInt(concertTimes.size())));

                perf.setCity(city);
                perf.setVenue(venue);

                // ---------------------
                // 1. CREATE LAYOUT
                // ---------------------

                VenueLayout layout = new VenueLayout();
                VenueType type = VenueType.values()[random.nextInt(VenueType.values().length)];
                layout.setType(type);
                venueLayoutRepository.save(layout);

                perf.setVenueLayout(layout);

                performanceRepository.save(perf); // PERF MUST BE SAVED HERE

                // ---------------------
                // 2. CREATE SEATMAP DATA
                // ---------------------

                if (type == VenueType.SEATED) {

                    for (int row = 1; row <= 10; row++) {
                        for (int num = 1; num <= 15; num++) {

                            VenueSeat vs = new VenueSeat();
                            vs.setLayout(layout);
                            vs.setRow(row);
                            vs.setSeatNumber(num);
                            vs.setCategory("REGULAR");
                            venueSeatRepository.save(vs);

                            PerformanceSeat ps = new PerformanceSeat();
                            ps.setPerformance(perf);
                            ps.setSeat(vs);
                            ps.setBooked(false);
                            ps.setPrice(faker.number().randomDouble(2, 20, 120));

                            performanceSeatRepository.save(ps);
                        }
                    }
                }

                if (type == VenueType.SECTOR) {

                    for (int s = 1; s <= 3; s++) {

                        VenueSector sector = new VenueSector();
                        sector.setLayout(layout);
                        sector.setName("Sector " + s);
                        sector.setCategory("STANDARD");
                        sector.setCapacity(random.nextInt(80) + 20);
                        venueSectorRepository.save(sector);

                        PerformanceSector perfSector = new PerformanceSector();
                        perfSector.setPerformance(perf);
                        perfSector.setSector(sector);
                        perfSector.setAvailable(sector.getCapacity());
                        perfSector.setPrice(faker.number().randomDouble(2, 15, 80));

                        performanceSectorRepository.save(perfSector);
                    }
                }

                if (type == VenueType.STANDING) {
                    // standing = simplest type
                    // add virtual capacity
                    // we will handle via PerformanceSector or new PerfStanding model later
                }
            }
        }
    }

}
