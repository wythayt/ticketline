package ticketline.application.pdf;

import org.springframework.stereotype.Component;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.application.ticket.TicketQrPayloadFactory;
import ticketline.application.ticket.TicketQrService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Maps domain objects into {@link TicketPdfModel} for rendering.
 *
 * Also prepares QR code bytes for each ticket by building a QR payload and
 * delegating QR generation to the QR service.
 */
@Component
public class TicketPdfMapper {

    private final TicketQrPayloadFactory qrPayloadFactory;
    private final TicketQrService qrService;

    public TicketPdfMapper(TicketQrPayloadFactory qrPayloadFactory, TicketQrService qrService) {
        this.qrPayloadFactory = qrPayloadFactory;
        this.qrService = qrService;
    }

    /**
     * Creates a PDF model for the given performance and tickets.
     *
     * @param performance performance information (event, venue, date/time)
     * @param tickets     tickets to include
     * @return prepared PDF model used by the renderer
     */
    public TicketPdfModel fromTickets(Performance performance, List<Ticket> tickets) {
        return new TicketPdfModel(
            performance.getEvent().getTitle(),
            toDateTime(performance),
            performance.getVenue(),
            tickets.stream().map(t -> toLine(t, performance)).toList()
        );
    }

    /**
     * Converts performance date and time into a {@link LocalDateTime}.
     *
     * @param performance performance to convert
     * @return combined date-time
     */
    private LocalDateTime toDateTime(Performance performance) {
        return LocalDateTime.of(performance.getDate(), performance.getTime());
    }

    /**
     * Maps one domain ticket into a PDF ticket line, including QR code bytes.
     *
     * @param ticket       domain ticket
     * @param performance  performance used to enrich QR payload (performanceId)
     * @return PDF ticket line
     */
    private TicketPdfModel.TicketLine toLine(Ticket ticket, Performance performance) {
        TicketQrPayloadDto payload = switch (ticket.getVenueType()) {
            case SEATED -> qrPayloadFactory.forSeated(
                ticket.getTicketId(),
                performance.getPerformanceId(),
                ticket.getRowNumber(),
                ticket.getSeatNumber()
            );
            case SECTOR -> qrPayloadFactory.forSector(
                ticket.getTicketId(),
                performance.getPerformanceId(),
                ticket.getSectorName(),
                ticket.getSeatNumber()
            );
            case STANDING -> qrPayloadFactory.forStanding(
                ticket.getTicketId(),
                performance.getPerformanceId()
            );
        };

        byte[] qrPng = qrService.generateQrPng(payload);

        return new TicketPdfModel.TicketLine(
            ticket.getTicketNumber(),
            payload.display,
            1,
            BigDecimal.valueOf(ticket.getPrice()),
            qrPng
        );
    }
}
