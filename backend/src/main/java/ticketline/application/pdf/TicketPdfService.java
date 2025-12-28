package ticketline.application.pdf;

import org.springframework.stereotype.Service;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.util.List;

/**
 * Application service for generating ticket PDFs.
 *
 * Coordinates mapping domain objects into a PDF model and delegating rendering
 * to the configured renderer implementation.
 */
@Service
public class TicketPdfService {

    private final TicketPdfRenderer renderer;
    private final TicketPdfMapper mapper;

    /**
     * Creates a new ticket PDF service.
     *
     * @param renderer component responsible for rendering PDF output
     * @param mapper mapper converting domain data into PDF model
     */
    public TicketPdfService(
        TicketPdfRenderer renderer,
        TicketPdfMapper mapper
    ) {
        this.renderer = renderer;
        this.mapper = mapper;
    }

    /**
     * Generates a ticket PDF for the given performance and tickets.
     *
     * @param performance performance the tickets belong to
     * @param tickets list of tickets to include in the PDF
     * @return generated ticket PDF as byte array
     */
    public byte[] generate(
        Performance performance,
        List<Ticket> tickets
    ) {
        TicketPdfModel model = mapper.fromTickets(performance, tickets);
        return renderer.render(model);
    }
}
