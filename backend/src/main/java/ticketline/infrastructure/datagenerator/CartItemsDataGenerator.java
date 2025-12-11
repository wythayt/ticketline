package ticketline.infrastructure.datagenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import ticketline.application.CartService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;

@Component
public class CartItemsDataGenerator implements CommandLineRunner {
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final PerformanceRepository performanceRepository;

    public CartItemsDataGenerator(CartService cartService, CartRepository cartRepository, UserRepository userRepository, PerformanceRepository performanceRepository) {
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.performanceRepository = performanceRepository;
    }

    public void createTestUser() {
        if (userRepository.findByEmail("test@example.com") != null) {
            return;
        }

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String rawPassword = "Test1234!";
        String hashedPassword = passwordEncoder.encode(rawPassword);

        User testUser = new User();
        testUser.setFirstName("Teat");
        testUser.setLastName("User");
        testUser.setEmail("test@example.com");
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
        User testUser = userRepository.findByEmail("test@example.com");
        for (long eventId = 1; eventId <= 5; eventId++) {
            cartService.addTicketToCart(testUser.getId(), eventId, 1);
        }
        Performance performance = performanceRepository.findByPerformanceId(3L);
        performance.setAvailableTickets(0);
        performanceRepository.save(performance);
    }

    @Override
    public void run(String... args) {
        if(cartRepository.count() == 0) {
            createTestUser();
            addPerformanceToTestUserCart();
        }
    }
}
