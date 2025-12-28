package ticketline.application.ticket;

import ticketline.domain.model.CartItem;
import ticketline.domain.model.Ticket;

import java.util.List;

/**
 * Service responsible for creating tickets based on cart items.
 *
 * <p>Used during checkout after successful payment to convert
 * reserved cart items into persisted ticket entities.</p>
 */
public interface TicketCreationService {

    /**
     * Creates tickets from the given cart items for a specific user.
     *
     * @param userId id of the user owning the cart
     * @param cartItems cart items to be converted into tickets
     * @return list of created tickets
     */
    List<Ticket> createTicketsFromCart(long userId, List<CartItem> cartItems);
}
