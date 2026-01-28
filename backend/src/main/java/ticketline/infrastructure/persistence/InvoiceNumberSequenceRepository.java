package ticketline.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repository for accessing and updating the invoice number sequence.
 *
 * This repository is used exclusively by the InvoiceNumberGeneratorService
 * to retrieve or create the yearly counter that ensures invoice numbers
 * remain unique and sequential.
 */
public interface InvoiceNumberSequenceRepository
    extends JpaRepository<InvoiceNumberSequence, Long> {

    /**
     * Returns the stored counter for the given year, if it exists.
     * Example: find the counter for 2025 to generate "INV-2025-000123".
     */
    Optional<InvoiceNumberSequence> findByYearValue(int yearValue);


    /**
     * Loads the sequence for the given year and locks the row.
     * Ensures only one thread can increment the counter at a time,
     * preventing duplicate invoice numbers.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InvoiceNumberSequence s WHERE s.yearValue = :year")
    Optional<InvoiceNumberSequence> lockByYear(@Param("year") int year);

}
