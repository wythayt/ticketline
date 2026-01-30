package ticketline.application;

import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.AddressDto;
import ticketline.api.dto.CheckoutDto;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;

/**
 * Application service for managing the checkout lifecycle.
 * Handles checkout creation, status retrieval, payment confirmation and cancellation.
 */
public interface CheckoutService {

    /**
     * Starts a new checkout process for the given user.
     *
     * @param userId the ID of the user starting the checkout
     * @return the ID of the created checkout
     */
    long startCheckout(long userId);

    /**
     * Retrieves the current status of the specified checkout.
     *
     * @param checkoutId the ID of the checkout
     * @param userId     the ID of the user requesting the status (optional)
     * @return the CheckoutDto representing the current status
     */
    CheckoutDto getStatus(long checkoutId, Long userId);

    void pay(long checkoutId, Long userId, String receiptEmail, AddressDto address, boolean sendReceiptToAddress);
    /**
     * Confirms payment for the specified checkout.
     *
     * @param checkoutId   the ID of the checkout
     * @param userId       the ID of the user making the payment (optional)
     * @param receiptEmail the email to send the receipt to
     * @param address      the billing address for the payment
     */
    void pay(long checkoutId, Long userId, String receiptEmail, AddressDto address);

    /**
     * Cancels the specified checkout.
     *
     * @param checkoutId the ID of the checkout to cancel
     * @param userId     the ID of the user requesting the cancellation (optional)
     */
    void cancel(long checkoutId, Long userId);

    /**
     * Expires checkouts that have exceeded the allowed time limit.
     * This method should be called periodically to clean up expired checkouts.
     */
    void expireExpiredCheckouts();

    /**
     * Buys a reserved ticket.
     *
     * @param ticketInfo the information of the ticket to be purchased
     * @return the ID of the purchased ticket
     */
    long buyReservedTicket(TicketInfo ticketInfo);

    /**
     * Retrieves the open cart checkout ID for the specified user.
     *
     * @param userId the ID of the user
     * @return the ID of the open cart checkout, or null if none exists
     */
    Long getOpenCartCheckoutId(Long userId);

    /**
     * Releases tickets associated with the specified checkout ID.
     *
     * @param id the ID of the checkout whose tickets are to be released
     */
    void releaseTickets(long id);
}
