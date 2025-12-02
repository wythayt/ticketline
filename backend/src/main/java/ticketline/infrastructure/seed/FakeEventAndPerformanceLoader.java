package ticketline.infrastructure.seed;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.Types.EventCategory;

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

    public FakeEventAndPerformanceLoader(EventRepository eventRepository, PerformanceRepository performanceRepository) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
    }

    @Override
    public void run(String... args) {

        if (eventRepository.count() > 0) {
            return;
        }

        List<Event> events = new ArrayList<>();
        List<Performance> performances = new ArrayList<>();
        EventCategory[] categories = EventCategory.values();

        for (int i = 0; i < 20; i++) {

            Event event = new Event();

            event.setTitle(faker.artist().name() + " Live");
            event.setDescription(faker.lorem().sentence(15));
            event.setCategory(categories[random.nextInt(categories.length)]);
            event.setDuration(faker.number().numberBetween(30, 240));
            event.setOrganizationName(faker.company().name());
            event.setImage(images.get(random.nextInt(images.size())));


            int countPerformances = random.nextInt(5) + 1;

            for (int p = 0; p < countPerformances; p++) {
                Performance perf = new Performance();

                perf.setEvent(event);
                perf.setDate(LocalDate.now().plusDays(random.nextInt(365)));
                perf.setTime(concertTimes.get(random.nextInt(concertTimes.size())));
                perf.setPrice(faker.number().randomDouble(2, 20, 150));
                perf.setAvailableTickets(faker.number().numberBetween(50, 500));

                String city = faker.address().city();

                List<String> cityVenues = venuesByCity.getOrDefault(
                    city,
                    List.of("City Convention Center", "Main Hall", "Grand Arena")
                );

                String venue = cityVenues.get(random.nextInt(cityVenues.size()));

                perf.setLocation(city + " , " + venue);


                performances.add(perf);
            }

            events.add(event);
        }

        eventRepository.saveAll(events);
        performanceRepository.saveAll(performances);
    }
}
