package ticketline.application.ticket;

import ticketline.domain.model.CartItem;
import ticketline.domain.model.Ticket;

import java.util.List;

public interface TicketCreationService {
    List<Ticket> createTicketsFromCart(long userId, List<CartItem> cartItems);
}
