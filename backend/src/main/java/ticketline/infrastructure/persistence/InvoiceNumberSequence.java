package ticketline.infrastructure.persistence;

import jakarta.persistence.*;

/**
 * Technical persistence entity used to generate sequential invoice numbers.
 *
 * This entity is NOT part of the domain model.
 * It exists only as a mechanism for storing counters used by the invoice number generator.
 *
 * Example invoice number format: INV-2025-000001
 */
@Entity
@Table(name = "invoice_number_sequence")
public class InvoiceNumberSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The year for which the counter applies.
     * Renamed to avoid conflicts with SQL reserved word "YEAR".
     *
     * Example: 2025
     */
    @Column(name = "year_value", nullable = false, unique = true)
    private int yearValue;

    /**
     * Sequential counter for invoices within the year.
     * Example: 1 → 2 → 3 → …
     */
    @Column(nullable = false)
    private long counter;

    public InvoiceNumberSequence() {}

    public InvoiceNumberSequence(int yearValue, long counter) {
        this.yearValue = yearValue;
        this.counter = counter;
    }

    public Long getId() {
        return id;
    }

    public int getYearValue() {
        return yearValue;
    }

    public void setYearValue(int yearValue) {
        this.yearValue = yearValue;
    }

    public long getCounter() {
        return counter;
    }

    public void setCounter(long counter) {
        this.counter = counter;
    }
}
