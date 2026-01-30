package ticketline.application;

import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;

import java.time.LocalDateTime;

/**
 * Service for managing ticket reservations.
 */
public interface ReservationService {

    /**
     * Reserves tickets for the given user.
     *
     * @param user the user for whom to reserve tickets
     */
    void reserveTickets(User user);

    /**
     * Releases a reserved ticket for the given user.
     *
     * @param userId       the ID of the user
     * @param ticketInfoId the ID of the ticket info to release
     */
    void releaseTicket(long userId, long ticketInfoId);

    /**
     * Retrieves the expiration date of a reservation.
     *
     * @param ticketInfoId the ID of the ticket info
     * @return the expiration date of the reservation
     */
    LocalDateTime getExpirationDate(long ticketInfoId);

    /**
     * Buys a reserved ticket for the given user.
     *
     * @param userId   the ID of the user
     * @param ticketId the ID of the ticket to buy
     * @return the ID of the purchased ticket
     */
    long buyTicket(long userId, long ticketId);

    /**
     * Checks for expired reservations and releases them.
     */
    void checkReservationsExpiration();
}
