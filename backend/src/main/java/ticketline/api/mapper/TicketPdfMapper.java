package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDateTime;
import java.util.List;


/**
 * Converts domain ticket and performance data into a model
 * suitable for ticket PDF generation.
 *
 * Keeps formatting and presentation logic out of the domain layer.
 */
@Component
public class TicketPdfMapper {

    public TicketPdfModel fromTickets(
        Performance performance,
        List<Ticket> tickets
    ) {
        return new TicketPdfModel(
            performance.getEvent().getTitle(),
            toDateTime(performance),
            performance.getVenue(),
            tickets.stream()
                .map(this::toLine)
                .toList()
        );
    }

    private LocalDateTime toDateTime(Performance performance) {
        return LocalDateTime.of(
            performance.getDate(),
            performance.getTime()
        );
    }

    private TicketPdfModel.TicketLine toLine(Ticket ticket) {
        return new TicketPdfModel.TicketLine(
            ticket.getTicketNumber(),
            formatSeatOrSector(ticket),
            1,
            java.math.BigDecimal.valueOf(ticket.getPrice())
        );
    }

    private String formatSeatOrSector(Ticket ticket) {
        return switch (ticket.getVenueType()) {

            case SEATED -> "Row " + ticket.getRowNumber()
                + ", Seat " + ticket.getSeatNumber();

            case SECTOR -> "Sector " + ticket.getSectorName();

            case STANDING -> "Standing (" + ticket.getSectorName() + ")";

        };
    }
}
