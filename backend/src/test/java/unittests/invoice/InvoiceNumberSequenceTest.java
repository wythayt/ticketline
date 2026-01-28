package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.infrastructure.persistence.InvoiceNumberSequence;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InvoiceNumberSequence entity.
 * Ensures constructors, getters and setters work correctly.
 */
public class InvoiceNumberSequenceTest {

    @Test
    void constructor_setsFieldsCorrectly() {
        InvoiceNumberSequence seq = new InvoiceNumberSequence(2025, 10);

        assertEquals(2025, seq.getYearValue());
        assertEquals(10, seq.getCounter());
    }

    @Test
    void settersAndGetters_workCorrectly() {
        InvoiceNumberSequence seq = new InvoiceNumberSequence();

        seq.setYearValue(2030);
        seq.setCounter(50);

        assertEquals(2030, seq.getYearValue());
        assertEquals(50, seq.getCounter());
    }

    @Test
    void id_defaultIsNull() {
        InvoiceNumberSequence seq = new InvoiceNumberSequence();
        assertNull(seq.getId(), "JPA ID should be null until persisted");
    }
}
