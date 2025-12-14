package ticketline.application.pdf;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TicketPdfService {

    private final TicketPdfRenderer renderer;

    public TicketPdfService(TicketPdfRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] generate(UUID purchaseId) {
        // ВРЕМЕННО: фейковая модель, чтобы проверить PDF
        TicketPdfModel model = new TicketPdfModel(
            "Test Event",
            java.time.LocalDateTime.now(),
            "Test Venue",
            java.util.List.of(
                new TicketPdfModel.TicketLine(
                    "TICKET-123",
                    "Row A Seat 10",
                    1,
                    new java.math.BigDecimal("49.90")
                )
            )
        );

        return renderer.render(model);
    }
}