package ticketline.api;

import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import ticketline.api.dto.CheckoutDto;
import ticketline.api.dto.PayRequestDto;
import ticketline.application.CheckoutService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

/**
 * REST endpoint for managing the checkout lifecycle.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutEndpoint {

    private final CheckoutService checkoutService;
    private final UserRepository userRepository;

    public CheckoutEndpoint(
        CheckoutService checkoutService,
        UserRepository userRepository
    ) {
        this.checkoutService = checkoutService;
        this.userRepository = userRepository;
    }


    /**
     * Starts a new checkout session for the authenticated user.
     */
    @PostMapping
    public long startCheckout(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return checkoutService.startCheckout(user.getId());
    }

    /**
     * Returns an open cart checkout session id if one exists.
     */
    @GetMapping("/open/cart")
    public Long getOpenCartCheckoutId(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return checkoutService.getOpenCartCheckoutId(user.getId());
    }

    /**
     * Returns the current state of a checkout session.
     */
    @GetMapping("/{checkoutId}")
    public CheckoutDto getStatus(
        @PathVariable("checkoutId") long checkoutId,
        Authentication authentication
    ) {
        User user = getAuthenticatedUser(authentication);
        return checkoutService.getStatus(checkoutId, user.getId());
    }

    /**
     * Confirms the payment for a checkout session.
     */
    @PostMapping("/{checkoutId}/pay")
    public void pay(
        @PathVariable("checkoutId") long checkoutId,
        @RequestBody(required = false) @Valid PayRequestDto body,
        Authentication authentication
    ) {
        User user = getAuthenticatedUser(authentication);
        String receiptEmail = (body == null) ? null : body.receiptEmail();
        var address = (body == null) ? null : body.address();
        checkoutService.pay(checkoutId, user.getId(), receiptEmail, address, true);
    }

    /**
     * Cancels an open checkout session.
     */
    @PostMapping("/{checkoutId}/cancel")
    public void cancel(
        @PathVariable("checkoutId") long checkoutId,
        Authentication authentication
    ) {
        User user = getAuthenticatedUser(authentication);
        checkoutService.cancel(checkoutId, user.getId());
    }

    /**
     * Extracts authenticated User from Spring Security context.
     *
     * JWT filter sets:
     *   Authentication.principal = String (email)
     */
    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("User not authenticated");
        }

        String email = authentication.getName();
        System.out.println("JWT EMAIL = [" + email + "]");

        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                new AccessDeniedException("User not found: " + email)
            );
    }

}
