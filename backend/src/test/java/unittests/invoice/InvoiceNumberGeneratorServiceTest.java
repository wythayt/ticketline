package unittests.invoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ticketline.infrastructure.persistence.InvoiceNumberGeneratorService;
import ticketline.infrastructure.persistence.InvoiceNumberSequence;
import ticketline.infrastructure.persistence.InvoiceNumberSequenceRepository;

import java.time.Year;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceNumberGeneratorServiceTest {

    private InvoiceNumberSequenceRepository repo;
    private InvoiceNumberGeneratorService service;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(InvoiceNumberSequenceRepository.class);
        service = new InvoiceNumberGeneratorService(repo);
    }

    @Test
    void generateInvoiceNumber_firstInvoiceOfYear_createsSequence() {

        int year = Year.now().getValue();

        when(repo.lockByYear(year))
            .thenReturn(Optional.empty());

        when(repo.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        String result = service.generateInvoiceNumber();

        assertEquals("INV-" + year + "-000001", result);
        verify(repo).save(any(InvoiceNumberSequence.class));
    }

    @Test
    void generateInvoiceNumber_existingSequence_incrementsCounter() {

        int year = Year.now().getValue();
        InvoiceNumberSequence seq = new InvoiceNumberSequence(year, 5);

        when(repo.lockByYear(year))
            .thenReturn(Optional.of(seq));

        when(repo.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        String result = service.generateInvoiceNumber();

        assertEquals("INV-" + year + "-000006", result);
        assertEquals(6, seq.getCounter());
    }

    @Test
    void generator_formatsNumbersCorrectly() {

        int year = Year.now().getValue();
        InvoiceNumberSequence seq = new InvoiceNumberSequence(year, 123);

        when(repo.lockByYear(year))
            .thenReturn(Optional.of(seq));

        when(repo.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        String result = service.generateInvoiceNumber();

        assertEquals("INV-" + year + "-000124", result);
    }

    @Test
    void generateCancellationInvoiceNumber_shouldIncrementSequence() {
        var year = Year.now().getValue();

        when(repo.lockByYear(year)).thenReturn(Optional.of(new InvoiceNumberSequence(year, 5L)));

        String result = service.generateCancellationInvoiceNumber();

        assertThat(result).isEqualTo("CIN-" + year + "-000006");
    }

}

