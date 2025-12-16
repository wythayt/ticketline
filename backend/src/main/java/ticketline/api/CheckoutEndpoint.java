package ticketline.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.CheckoutDto;
import ticketline.application.CheckoutService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

/**
 * REST endpoint for managing the checkout lifecycle.
 * Handles checkout creation, status retrieval, payment confirmation and cancellation.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutEndpoint {

    private final CheckoutService checkoutService;
    private final UserRepository userRepository;

    public CheckoutEndpoint(CheckoutService checkoutService,
                            UserRepository userRepository) {
        this.checkoutService = checkoutService;
        this.userRepository = userRepository;
    }

    /**
     * Starts a new checkout session or returns an existing open checkout
     * for the authenticated user.
     *
     * @param authentication current authentication context
     * @return the identifier of the checkout session
     */
    @PostMapping
    public long startCheckout(Authentication authentication) {
        Long userId = resolveUserId(authentication);
        String authName = (authentication == null) ? null : authentication.getName();
        return checkoutService.startCheckout(userRepository.findByEmail(authName));
    }

    /**
     * Returns the current state of a checkout session.
     *
     * @param checkoutId identifier of the checkout session
     * @param authentication current authentication context
     * @return checkout status and timing information
     */
    @GetMapping("/{checkoutId}")
    public CheckoutDto getStaus(@PathVariable long checkoutId,
                                   Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return checkoutService.getStatus(checkoutId, userId);
    }

    /**
     * Confirms the payment for a checkout session.
     *
     * @param checkoutId identifier of the checkout session
     * @param authentication current authentication context
     */
    @PostMapping("/{checkoutId}/pay")
    public void pay(@PathVariable long checkoutId,
                    Authentication authentication) {
        Long userId = resolveUserId(authentication);
        checkoutService.pay(checkoutId, userId);
    }

    /**
     * Cancels an open checkout session and releases all reserved resources.
     *
     * @param checkoutId identifier of the checkout session
     * @param authentication current authentication context
     */
    @PostMapping("/{checkoutId}/cancel")
    public void cancel(@PathVariable long checkoutId,
                       Authentication authentication) {
        Long userId = resolveUserId(authentication);
        checkoutService.cancel(checkoutId, userId);
    }

    /**
     * Resolves the user identifier from the authentication context.
     *
     * @param authentication current authentication context
     * @return user identifier or {@code null} if not resolved
     */
    private Long resolveUserId(Authentication authentication) {
        String authName = (authentication == null) ? null : authentication.getName();
        if (authName == null) {
            return null;
        }

        User user = userRepository.findByEmail(authName);
        if (user != null) {
            return user.getId();
        } else {
            return null;
        }
    }
}