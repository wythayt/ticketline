package integrationtest;

import org.junit.jupiter.api.Test;
import ticketline.api.mapper.TicketPdfMapper;
import ticketline.api.mapper.TicketPdfMapper;
import ticketline.application.pdf.TicketPdfService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.pdf.OpenPdfTicketRenderer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TicketPdfIntegrationTest {

    @Test
    void generate_real_ticket_pdf_file() throws Exception {

        // given: real mapper + renderer
        TicketPdfMapper mapper = new TicketPdfMapper();
        OpenPdfTicketRenderer renderer = new OpenPdfTicketRenderer();

        TicketPdfService service =
            new TicketPdfService(renderer, mapper);

        // domain data
        Event event = new Event();
        event.setTitle("Rock Concert");

        Performance performance = new Performance();
        performance.setEvent(event);
        performance.setDate(LocalDate.now());

        performance.setTime(LocalTime.now());
        performance.setVenue("Big Arena");

        Ticket ticket = new Ticket();
        ticket.setTicketNumber("T-001");
        ticket.setVenueType(VenueType.SEATED);
        ticket.setRowNumber(1);
        ticket.setSeatNumber(10);
        ticket.setPrice(50.0);
        ticket.setCreatedAt(Instant.now());

        List<Ticket> tickets = List.of(ticket);

        // when
        byte[] pdf = service.generate(performance, tickets);

        // then
        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(100);

        Path output = Path.of("target/pdf-tests/ticket.pdf");
        Files.write(output, pdf);

        assertThat(Files.exists(output)).isTrue();

        System.out.println("PDF generated at: " + output.toAbsolutePath());
    }
}
