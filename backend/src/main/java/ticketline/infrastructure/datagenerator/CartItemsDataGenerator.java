package ticketline.infrastructure.datagenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import ticketline.application.CartService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.EventRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueLayoutRepository;

import java.time.LocalDate;
import java.time.LocalTime;

@Order(2)
@Component
@Profile("test")
public class CartItemsDataGenerator implements CommandLineRunner {
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final PerformanceRepository performanceRepository;
    private final VenueLayoutRepository venueLayoutRepository;
    private final EventRepository eventRepository;

    public CartItemsDataGenerator(CartService cartService, CartRepository cartRepository, UserRepository userRepository, PerformanceRepository performanceRepository, VenueLayoutRepository venueLayoutRepository, EventRepository eventRepository) {
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.performanceRepository = performanceRepository;
        this.venueLayoutRepository = venueLayoutRepository;
        this.eventRepository = eventRepository;
    }

    public void createTestUser() {
        if (userRepository.findByEmail("testcart@example.com") != null) {
            return;
        }

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String rawPassword = "Test1234!";
        String hashedPassword = passwordEncoder.encode(rawPassword);

        User testUser = new User();
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("testcart@example.com");
        testUser.setPasswordHash(hashedPassword);
        testUser.setRole("CUSTOMER");
        testUser.setFailedAttempts(0);
        testUser.setLocked(false);
        testUser.setTokenVersion(0);
        testUser.setLockReason(null);
        testUser.setLockTimestamp(null);
        testUser.setLastLoginAt(null);

        userRepository.save(testUser);
    }

    public void addPerformanceToTestUserCart() {
        User testUser = userRepository.findByEmail("testcart@example.com");


        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.STANDING);
        venueLayout = venueLayoutRepository.save(venueLayout);

        for (long eventId = 1; eventId <= 5; eventId++) {
            Performance performance = new Performance();
            performance.setStandingPrice(500.0 - eventId * 10);
            performance.setDate(LocalDate.now().plusDays(eventId));
            performance.setTime(LocalTime.of(19, 0));
            performance.setCity("Example City");
            performance.setVenue("Example Venue");
            performance.setVenueLayout(venueLayout);
            performance.setStandingAvailability(20);

            System.out.println("EVENT COUNT = " + eventRepository.count());
            Event event = eventRepository.findByEventId(eventId);
            if (event == null) {
                continue;
            }

            performance.setEvent(event);
            performanceRepository.save(performance);

            cartService.addStandingToCart(testUser.getId(), performance.getPerformanceId(), 1);

            if(eventId == 3) {
                performance.setStandingAvailability(0);
                performanceRepository.save(performance);
            }
        }
    }

    @Override
    public void run(String... args) {
        if(cartRepository.count() == 0) {
            createTestUser();
            addPerformanceToTestUserCart();
        }
    }
}
