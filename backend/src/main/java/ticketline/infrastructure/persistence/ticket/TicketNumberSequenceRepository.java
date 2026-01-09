package ticketline.infrastructure.persistence.ticket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import java.util.Optional;

/**
 * Repository for managing the ticket number sequence.
 *
 * <p>Uses a pessimistic write lock to ensure that ticket numbers
 * are generated in a thread-safe and transactional manner.</p>
 */
public interface TicketNumberSequenceRepository
    extends JpaRepository<TicketNumberSequence, String> {

    /**
     * Locks and returns the ticket number sequence row.
     *
     * <p>The pessimistic write lock guarantees that only one transaction
     * can increment the ticket sequence at a time.</p>
     *
     * @return locked ticket number sequence
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TicketNumberSequence s where s.id = 'TICKET_SEQ'")
    Optional<TicketNumberSequence> lock();
}
