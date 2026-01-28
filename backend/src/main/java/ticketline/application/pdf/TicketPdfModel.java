package ticketline.application.pdf;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Presentation model used for ticket PDF generation.
 *
 * Contains all user-facing information required to render
 * one or more tickets for a specific performance.
 *
 * This model is assembled at the application layer and passed
 * to the PDF generator. It contains no domain logic.
 */
public record TicketPdfModel(
    String eventName,
    LocalDateTime performanceDateTime,
    String venueName,
    List<TicketLine> tickets
) {

    /**
     * Represents a single ticket line within a ticket PDF.
     *
     * Each line corresponds to one or more identical tickets,
     * grouped for presentation purposes.
     */
    public record TicketLine(
        String ticketNumber,
        String seatOrSector,
        int quantity,
        BigDecimal price,
        byte[] qrPngBytes
    ) {}
}
