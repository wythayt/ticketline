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

    long startCheckout(long userId);

    CheckoutDto getStatus(long checkoutId, Long userId);

    void pay(long checkoutId, Long userId, String receiptEmail, AddressDto address, boolean sendReceiptToAddress);


  void cancel(long checkoutId, Long userId);

    void expireExpiredCheckouts();

    long buyReservedTicket(TicketInfo ticketInfo);

    Long getOpenCartCheckoutId(Long userId);

    void releaseTickets(long id);
}
