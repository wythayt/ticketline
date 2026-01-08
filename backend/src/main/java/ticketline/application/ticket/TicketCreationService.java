package ticketline.application.ticket;

import ticketline.domain.model.CartItem;
import ticketline.domain.model.Ticket;

import java.util.List;

/**
 * Service responsible for creating tickets based on cart items.
 *
 * <p>Used during checkout after successful payment to convert
 * reserved cart items into persisted ticket entities.</p>
 *
 * Notes:
 * - {@code orderId} must be provided (it will be stored in every created Ticket).
 * - {@code userId} must be provided (it will be stored in every created Ticket).
 */
public interface TicketCreationService {

    /**
     * Creates tickets from the given cart items for a specific user and order.
     *
     * <p>Each created {@link Ticket} MUST have:</p>
     * <ul>
     *   <li>{@code userId} set to the покупатель</li>
     *   <li>{@code orderId} set to the checkout/order identifier</li>
     * </ul>
     *
     * @param userId    id of the user owning the purchase
     * @param orderId   id of the checkout session / order (must be persisted into every ticket)
     * @param cartItems cart items to be converted into tickets
     * @return list of created tickets
     */
    List<Ticket> createTicketsFromCart(long userId, long orderId, List<CartItem> cartItems);
}
