package ticketline.application.pdf;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TicketPdfModel(
    String eventName,
    LocalDateTime performanceDateTime,
    String venueName,
    List<TicketLine> tickets
) {

    public record TicketLine(
        String ticketNumber,
        String seatOrSector,
        int quantity,
        BigDecimal price
    ) {}
}
