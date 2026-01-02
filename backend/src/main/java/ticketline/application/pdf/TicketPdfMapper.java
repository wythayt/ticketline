package ticketline.application.pdf;

import org.springframework.stereotype.Component;
import ticketline.application.ticket.TicketQrService;
import ticketline.application.ticket.TicketScanUrlBuilder;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Maps domain tickets and performance data into {@link TicketPdfModel}
 * used for PDF rendering.
 *
 * Responsible for building scan URLs and generating QR code PNG bytes.
 */
@Component
public class TicketPdfMapper {

    private final TicketScanUrlBuilder scanUrlBuilder;
    private final TicketQrService qrService;

    /**
     * Creates a mapper with required QR and URL dependencies.
     *
     * @param scanUrlBuilder builds public scan URLs for tickets
     * @param qrService generates QR code images
     */
    public TicketPdfMapper(TicketScanUrlBuilder scanUrlBuilder, TicketQrService qrService) {
        this.scanUrlBuilder = scanUrlBuilder;
        this.qrService = qrService;
    }

    /**
     * Creates a PDF model for the given performance and tickets.
     *
     * @param performance performance information (event, venue, date/time)
     * @param tickets tickets to include in the PDF
     * @return prepared PDF model
     */
    public TicketPdfModel fromTickets(Performance performance, List<Ticket> tickets) {
        return new TicketPdfModel(
            performance.getEvent().getTitle(),
            toDateTime(performance),
            performance.getVenue(),
            tickets.stream().map(this::toLine).toList()
        );
    }

    /**
     * Combines performance date and time into a {@link LocalDateTime}.
     *
     * @param performance performance entity
     * @return combined date-time
     */
    private LocalDateTime toDateTime(Performance performance) {
        return LocalDateTime.of(performance.getDate(), performance.getTime());
    }

    /**
     * Maps a single domain ticket into a PDF ticket line.
     *
     * Generates a scan URL and corresponding QR code PNG bytes.
     *
     * @param ticket domain ticket
     * @return PDF ticket line
     */
    private TicketPdfModel.TicketLine toLine(Ticket ticket) {
        String place = buildPlace(ticket);

        String url = scanUrlBuilder.build(ticket.getTicketNumber());
        byte[] qrPngBytes = qrService.generateQrPng(url);

        return new TicketPdfModel.TicketLine(
            ticket.getTicketNumber(),
            place,
            1,
            BigDecimal.valueOf(ticket.getPrice()),
            qrPngBytes
        );
    }

    /**
     * Builds a human-readable seat or sector description.
     *
     * @param ticket domain ticket
     * @return formatted place description
     */
    private String buildPlace(Ticket ticket) {

        Integer row = ticket.getRowNumber();
        Integer seat = ticket.getSeatNumber();
        String sector = ticket.getSectorName();

        if (row != null && seat != null) {
            return "Row " + row + ", Seat " + seat;
        }

        if (sector != null && !sector.isBlank()) {
            if (seat != null) return sector + " - Seat " + seat;
            return sector;
        }

        if (ticket.getVenueType() != null && ticket.getVenueType().name().equals("STANDING")) {
            return "Standing";
        }

        return "—";
    }
}
