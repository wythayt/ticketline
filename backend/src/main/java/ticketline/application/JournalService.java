package ticketline.application;

import ticketline.api.dto.JournalTicketDto;
import ticketline.domain.model.CartItem;

import java.util.List;

public interface JournalService {

    /**
     * Add a purchased ticket entry to the user's journal.
     *
     * @param userId id of the user who purchased the ticket
     * @param cartItem cart item to map into a journal entry
     * @param receiptId id of the receipt/invoice created for the purchase
     */
    void addPurchasedTicketToJournal(long userId, CartItem cartItem, long receiptId);

    /**
     * Retrieve all purchased tickets from the user's journal.
     *
     * @param userId id of the user whose journal entries are requested
     * @return list of purchased journal ticket DTOs
     */
    List<JournalTicketDto> getAllPurchasedTickets(long userId);

    /**
     * Retrieve all canceled tickets from the user's journal.
     *
     * @param userId id of the user whose canceled tickets are requested
     * @return list of canceled journal ticket DTOs
     */
    List<JournalTicketDto> getAllCanceledTickets(long userId);

    /**
     * Retrieve the receipt id for a given journal ticket entry.
     *
     * @param ticketId id of the journal ticket entry
     * @return receipt id linked to the ticket entry
     */
    long getReceiptId(long ticketId);

    void refreshTicketStatuses();
}
