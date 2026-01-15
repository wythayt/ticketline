package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Reservation findReservationByTicketInfo(TicketInfo ticketInfo);
}
