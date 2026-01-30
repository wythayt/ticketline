package ticketline.application;

import ticketline.api.dto.JournalTicketDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.TicketInfo;

import java.util.List;

/**
 * Service for managing user journal entries related to ticket purchases,
 * cancellations, reservations, and past tickets.
 */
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
     * Retrieve all past tickets from the user's journal.
     *
     * @param userId id of the user whose past tickets are requested
     * @return list of past journal ticket DTOs
     */
    List<JournalTicketDto> getAllPastTickets(long userId);

    /**
     * Retrieve all reserved tickets from the user's journal.
     *
     * @param userId id of the user whose reserved tickets are requested
     * @return list of reserved journal ticket DTOs
     */
    List<JournalTicketDto> getAllReservedTickets(long userId);

    /**
     * Retrieve the receipt id for a given journal ticket entry.
     *
     * @param ticketId id of the journal ticket entry
     * @return receipt id linked to the ticket entry
     */
    long getReceiptId(long ticketId);

    /**
     * Cancel a ticket in the user's journal.
     *
     * @param userId id of the user requesting the cancellation
     * @param ticketId id of the ticket to be canceled
     */
    void cancelTicket(long userId, long ticketId);

    /**
     * Refresh the statuses of all tickets in the journal.
     * This might involve checking external systems or databases
     * to update the current status of each ticket.
     */
    void refreshTicketStatuses();

    /**
     * Add a reservation entry to the journal.
     *
     * @param ticketInfo ticket information to be added as a reservation
     */
    void addReservationToJournal(TicketInfo ticketInfo);

    /**
     * Delete a reservation entry from the journal.
     *
     * @param ticketInfoId id of the ticket information to be deleted
     */
    void deleteReservationFromJournal(long ticketInfoId);

    /**
     * Retrieve ticket information by its id.
     *
     * @param ticketId id of the ticket information
     * @return TicketInfo object corresponding to the given id
     */
    TicketInfo getTicketInfo(long ticketId);
}
