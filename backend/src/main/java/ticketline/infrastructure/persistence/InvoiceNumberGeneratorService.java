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

        // Lock row or create new without saving yet
        InvoiceNumberSequence seq = repo.lockByYear(year)
            .orElseGet(() -> new InvoiceNumberSequence(year, 0));

        long next = seq.getCounter() + 1;
        seq.setCounter(next);

        // One single save
        repo.save(seq);

        return String.format("INV-%d-%06d", year, next);
    }

    /**
     * Generates the next cancellation invoice number for the current year.
     * Uses the same yearly counter as regular invoices but applies a CIN prefix.
     */
    @Transactional
    public String generateCancellationInvoiceNumber() {
        int year = Year.now().getValue();

        // Same sequence as regular invoices
        InvoiceNumberSequence seq = repo.lockByYear(year)
            .orElseGet(() -> new InvoiceNumberSequence(year, 0));

        long next = seq.getCounter() + 1;
        seq.setCounter(next);

        repo.save(seq);

        return String.format("CIN-%d-%06d", year, next);
    }
}
