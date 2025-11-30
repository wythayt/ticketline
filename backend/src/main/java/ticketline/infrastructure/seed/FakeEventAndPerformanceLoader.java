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
import java.util.Random;

@Component
public class FakeEventAndPerformanceLoader implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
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
                perf.setTime(LocalTime.of(random.nextInt(24), random.nextInt(60)));
                perf.setPrice(faker.number().randomDouble(2, 20, 150));
                perf.setAvailableTickets(faker.number().numberBetween(50, 500));

                performances.add(perf);
            }

            events.add(event);
        }

        eventRepository.saveAll(events);
        performanceRepository.saveAll(performances);
    }
}
