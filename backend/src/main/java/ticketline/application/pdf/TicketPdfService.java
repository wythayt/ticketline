package ticketline.application.pdf;

import org.springframework.stereotype.Service;
import ticketline.api.mapper.TicketPdfMapper;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.util.List;

@Service
public class TicketPdfService {

    private final TicketPdfRenderer renderer;
    private final TicketPdfMapper mapper;

    public TicketPdfService(
        TicketPdfRenderer renderer,
        TicketPdfMapper mapper
    ) {
        this.renderer = renderer;
        this.mapper = mapper;
    }

    public byte[] generate(
        Performance performance,
        List<Ticket> tickets
    ) {
        TicketPdfModel model = mapper.fromTickets(performance, tickets);
        return renderer.render(model);
    }
}