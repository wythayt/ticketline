package ticketline.application;

import ticketline.api.dto.CheckoutDto;
import ticketline.domain.model.User;

/**
 * Application service for managing the checkout lifecycle.
 * Handles checkout creation, status retrieval, payment confirmation and cancellation.
 */
public interface CheckoutService {

    /**
     * Starts a new checkout session or returns an existing open checkout
     * for the given user.
     *
     * @param user identifier of the user
     * @return identifier of the checkout session
     */
    Long startCheckout(User user);

    /**
     * Returns the current status of a checkout session.
     *
     * @param checkoutId identifier of the checkout session
     * @param userId identifier of the user
     * @return checkout status and timing information
     */
    CheckoutDto getStatus(long checkoutId, Long userId);

    /**
     * Confirms the payment for a checkout session.
     *
     * @param checkoutId identifier of the checkout session
     * @param userId identifier of the user
     */
    void pay(long checkoutId, Long userId);

    /**
     * Cancels an open checkout session and releases all reserved resources.
     *
     * @param checkoutId identifier of the checkout session
     * @param userId identifier of the user
     */
    void cancel(long checkoutId, Long userId);

    /**
     * Expires all open checkout sessions whose expiration time has passed
     * and releases their temporary reservations.
     * Intended to be called by a background worker.
     */
    void expireExpiredCheckouts();
}