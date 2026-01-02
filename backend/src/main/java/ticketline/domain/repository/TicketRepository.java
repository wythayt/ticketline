package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Ticket;

import java.util.List;
import java.util.Optional;

/**
 * Repository for accessing and managing {@link Ticket} entities.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * Returns all tickets for a given user and order.
     *
     * @param userId  id of the ticket owner
     * @param orderId id of the order (checkout/order identifier)
     * @return list of tickets belonging to the user and order
     */
    List<Ticket> findAllByUserIdAndOrderId(Long userId, Long orderId);

    /**
     * Finds a ticket by ticket number.
     *
     * @param ticketNumber ticket number
     * @return optional ticket
     */
    Optional<Ticket> findByTicketNumber(String ticketNumber);
}
