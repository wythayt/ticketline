package ticketline.infrastructure.persistence.ticket;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Sequence holder for ticket number generation.
 *
 * Stores a global counter used to generate unique ticket numbers.
 */
@Entity
public class TicketNumberSequence {

    @Id
    private String id = "TICKET_SEQ";

    private long counter;

    protected TicketNumberSequence() {
        // JPA
    }

    public long getCounter() {
        return counter;
    }

    public void setCounter(long counter) {
        this.counter = counter;
    }
}
