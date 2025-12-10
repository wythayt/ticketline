package ticketline.infrastructure.persistence;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

/**
 * Service responsible for generating unique invoice numbers.
 *
 * This is an infrastructure-level component (not part of the domain model).
 * It uses the InvoiceNumberSequence table to persist and increment
 * the invoice counter for each calendar year.
 *
 * Resulting format example: INV-2025-000001
 */
@Service
public class InvoiceNumberGeneratorService {

    private final InvoiceNumberSequenceRepository repo;

    public InvoiceNumberGeneratorService(InvoiceNumberSequenceRepository repo) {
        this.repo = repo;
    }

    /**
     * Generates the next invoice number for the current year.
     * Ensures atomicity via @Transactional to prevent duplicate numbers.
     */
    @Transactional
    public String generateInvoiceNumber() {
        int year = Year.now().getValue();

        // Try to lock existing sequence
        InvoiceNumberSequence seq = repo.lockByYear(year)
            .orElseGet(() -> {
                // Create initial sequence for this year
                InvoiceNumberSequence s = new InvoiceNumberSequence(year, 0);
                return repo.save(s);
            });

        long next = seq.getCounter() + 1;
        seq.setCounter(next);

        // save update
        repo.save(seq);

        return String.format("INV-%d-%06d", year, next);
    }
}
