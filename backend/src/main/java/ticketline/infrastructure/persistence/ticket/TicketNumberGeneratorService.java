package ticketline.infrastructure.persistence.ticket;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for generating unique ticket numbers.
 *
 * This is an infrastructure-level component (not part of the domain model).
 * It uses a single persisted sequence to ensure uniqueness.
 *
 * Resulting format example: TCK-00000001
 */
@Service
public class TicketNumberGeneratorService {

    private final TicketNumberSequenceRepository repo;

    public TicketNumberGeneratorService(TicketNumberSequenceRepository repo) {
        this.repo = repo;
    }

    /**
     * Generates the next ticket number.
     * Ensures atomicity via @Transactional to prevent duplicate numbers.
     */
    @Transactional
    public String generateTicketNumber() {

        TicketNumberSequence seq = repo.lock()
            .orElseGet(() -> new TicketNumberSequence());

        long next = seq.getCounter() + 1;
        seq.setCounter(next);

        repo.save(seq);

        return String.format("TCK-%08d", next);
    }
}
