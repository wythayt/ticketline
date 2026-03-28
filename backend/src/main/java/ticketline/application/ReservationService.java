package ticketline.application;

import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;

import java.time.LocalDateTime;

public interface ReservationService {

    void reserveTickets(User user);

    void releaseTicket(long userId, long ticketInfoId);

    LocalDateTime getExpirationDate(long ticketInfoId);

    long buyTicket(long userId, long ticketId);

    void checkReservationsExpiration();
}
