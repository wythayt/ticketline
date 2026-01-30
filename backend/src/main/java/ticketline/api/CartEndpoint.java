package ticketline.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.CartItemDto;
import ticketline.application.CartService;
import ticketline.application.MerchService;
import ticketline.application.ReservationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.User;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.UserRepository;

import java.util.List;

/**
 * REST endpoint for managing cart items and reward point discounts.
 */
@RestController
@RequestMapping("/api/cart")
public class CartEndpoint {

    private static final Logger LOG = LoggerFactory.getLogger(CartEndpoint.class);
    private final CartService cartService;
    private final UserRepository userRepository;
    private final ReservationService reservationService;

    private final MerchService merchService;

    public CartEndpoint(CartService cartService, UserRepository userRepository, ReservationService reservationService, MerchService merchService) {
        this.cartService = cartService;
        this.userRepository = userRepository;
        this.reservationService = reservationService;
        this.merchService = merchService;
    }

    /**
     * Retrieve cart items for a given user.
     * <p>
     * the id of the user whose cart should be returned
     *
     * @return a stream of CartItemDto representing items in the user's cart
     */
    @GetMapping
    public List<CartItemDto> getCartByUserId(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return List.of();
        }
        return cartService.getCartByUserId(userId);
    }

    /**
     * Reserve all tickets currently in the user's cart.
     *
     */
    @PostMapping("/reserveTickets")
    public void reserveTickets(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/reserveTickets - userId={}", userId);
        reservationService.reserveTickets(userRepository.findById(userId).orElse(null));
    }

    /**
     * Add a specified quantity of standing tickets for a performance to the user's cart.
     *
     * @param performanceId id of the performance to add
     * @param quantity      number of tickets to add
     */
    @PostMapping("/addStanding")
    public void addStandingToCart(Authentication authentication, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/add - userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        cartService.addStandingToCart(userId, performanceId, quantity);
    }

    /**
     * Add specific seats for a performance to the user's cart.
     * f
     *
     * @param performanceId id of the performance to add
     * @param seatIds       list of seat ids to add
     */
    @PostMapping("/addSeats")
    public void addSeatsToCart(Authentication authentication, @RequestParam("performanceId") long performanceId, @RequestParam("seatIds") List<Long> seatIds) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/addSeats - userId={}, performanceId={}, seatIds={}", userId, performanceId, seatIds);
        cartService.addSeatsToCart(userId, performanceId, seatIds);
    }

    /**
     * Add a specified quantity of tickets from a sector to the user's cart.
     *
     * @param performanceId id of the performance to add
     * @param sectorId      id of the sector to add from
     * @param quantity      number of tickets to add
     */
    @PostMapping("/addSector")
    public void addSectorToCart(Authentication authentication, @RequestParam("performanceId") long performanceId, @RequestParam("sectorId") long sectorId, @RequestParam("quantity") int quantity) {
        Long userId = resolveUserId(authentication);


        LOG.info("POST /api/cart/addSector - userId={}, performanceId={}, sectorId={}, quantity={}", userId, performanceId, sectorId, quantity);
        cartService.addSectorToCart(userId, performanceId, sectorId, quantity);
    }

    /**
     * Add a merch item to the user's cart.
     *
     * @param authentication current authentication
     * @param merchId the merch item id
     * @param quantity quantity to add
     */
    @PostMapping("/addMerch")
    public void addMerchToCart(Authentication authentication,
                               @RequestParam("merchId") long merchId,
                               @RequestParam("quantity") int quantity) {

        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }

        LOG.info("POST /api/cart/addMerch - userId={}, merchId={}, quantity={}", userId, merchId, quantity);
        cartService.addMerchToCart(userId, merchId, quantity);
    }


    /**
     * Changes the quantity of a merch item already present in the user's cart.
     * <p>
     * This endpoint updates the quantity of the underlying {@link ticketline.domain.model.Merch}
     * using the existing MerchService implementation.
     * <p>
     * If the quantity is set to {@code 0} or less, the merch item is removed
     * from the user's cart entirely.
     *
     * @param authentication the current authenticated user
     * @param merchId        the ID of the merch item
     * @param quantity       the new quantity to set
     */
    @PostMapping("/changeMerch")
    public void changeMerchQuantity(Authentication authentication,
                                    @RequestParam("merchId") long merchId,
                                    @RequestParam("quantity") int quantity) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }

        LOG.info("POST /api/cart/changeMerch - userId={}, merchId={}, quantity={}", userId, merchId, quantity);

        CartItem cartItem = cartService
            .getMerchCartItem(userId, merchId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Merch item not found in cart for userId=" + userId + ", merchId=" + merchId
            ));

        if (quantity <= 0) {
            cartService.deleteTicket(userId, cartItem.getCartItemId());
            return;
        }

        cartService.changeMerchCartItemQuantity(userId, merchId, quantity);
    }

    /**
     * Change the quantity of a specific ticket in the user's cart.
     *
     * @param performanceId id of the performance to update
     * @param quantity      new quantity to set for the ticket
     */
    @PostMapping("/change")
    public void changeTicketQuantity(Authentication authentication, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/change - userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        cartService.changeTicketQuantity(userId, performanceId, quantity);
    }

    /**
     * Remove a specific ticket from the user's cart.
     *
     * @param cartItemId id of the cart item to remove
     */
    @PostMapping("/delete")
    public void deleteTicket(Authentication authentication, @RequestParam("cartItemId") long cartItemId) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/delete - userId={}, cartItemId={}", userId, cartItemId);
        cartService.deleteTicket(userId, cartItemId);
    }


    /**
     * Get total price of all tickets in the user's cart.
     *
     * @return total price
     */
    @GetMapping("/total")
    public double getTotal(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return 0.0;
        }
        LOG.info("GET /api/cart/total - userId={}", userId);
        double total = cartService.getTotal(userId);
        LOG.info("GET /api/cart/total - userId={}, total={}", userId, total);
        return total;
    }

    /**
     * Returns the total reward points available from items in the cart.
     *
     * @param authentication current authentication
     * @return total reward points in the cart
     */
    @GetMapping("/rewardPointsTotal")
    public int getRewordPointsTotal(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return 0;
        }
        LOG.info("GET /api/cart/rewardPointsTotal - userId={}", userId);
        int itemCount = cartService.getTotalRewardPoints(userId);
        LOG.info("GET /api/cart/rewardPointsTotal - userId={}, itemCount={}", userId, itemCount);
        return itemCount;
    }

    /**
     * Returns the currently applied reward points discount for the cart.
     *
     * @param authentication current authentication
     * @return applied points discount
     */
    @GetMapping("/pointsDiscount")
    public int getPointsDiscount(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return 0;
        }
        LOG.info("GET /api/cart/pointsDiscount - userId={}", userId);
        int applied = cartService.getRewardPointsDiscount(userId);
        LOG.info("GET /api/cart/pointsDiscount - userId={}, applied={}", userId, applied);
        return applied;
    }

    /**
     * Applies a reward points discount to the cart.
     *
     * @param authentication current authentication
     * @param points points to apply as discount
     */
    @PostMapping("/pointsDiscount")
    public void setPointsDiscount(Authentication authentication, @RequestParam("points") int points) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return;
        }
        LOG.info("POST /api/cart/pointsDiscount - userId={}, points={}", userId, points);
        cartService.setRewardPointsDiscount(userId, points);
    }


    /**
     * Resolves the user ID from the given Authentication.
     * Takes the authenticated user's email from Spring Security
     * and finds the corresponding user in the database.
     * Returns null if the user is not authenticated
     * or if the user does not exist.
     *
     * @param authentication the current authentication
     * @return the user ID or null
     */
    private Long resolveUserId(Authentication authentication) {
        String authName = (authentication == null) ? null : authentication.getName();
        LOG.info("Resolving user id - authenticatedUser={}", authName == null ? "null" : authName);
        if (authName == null) {
            LOG.warn("No authenticated user available on request to /api/cart");
            return null;
        }

        User user = userRepository.findByEmail(authName);
        if (user != null) {
            LOG.debug("Resolved user id={} for email={}", user.getId(), authName);
            return user.getId();
        } else {
            LOG.warn("User not found for email={}", authName);
            return null;
        }
    }
}
