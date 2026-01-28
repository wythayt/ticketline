package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.application.pdf.TicketPdfMapper;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.pdf.TicketPdfRenderer;
import ticketline.application.pdf.TicketPdfService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TicketPdfServiceTest {

    private final TicketPdfRenderer renderer = mock(TicketPdfRenderer.class);
    private final TicketPdfMapper mapper = mock(TicketPdfMapper.class);

    private final TicketPdfService service =
        new TicketPdfService(renderer, mapper);

    @Test
    void generate_ticket_pdf_from_domain_data() {

        // given
        Performance performance = mock(Performance.class);
        List<Ticket> tickets = List.of(mock(Ticket.class));

        byte[] qr = new byte[] {1, 2, 3};

        TicketPdfModel model = new TicketPdfModel(
            "Event",
            LocalDateTime.now(),
            "Venue",
            List.of(
                new TicketPdfModel.TicketLine(
                    "T1",
                    "Row A Seat 1",
                    1,
                    BigDecimal.TEN,
                    qr
                )
            )
        );

        when(mapper.fromTickets(performance, tickets))
            .thenReturn(model);

        byte[] fakePdf = "PDF".getBytes();
        when(renderer.render(model)).thenReturn(fakePdf);

        // when
        byte[] pdf = service.generate(performance, tickets);

        // then
        assertThat(pdf).isEqualTo(fakePdf);
        verify(mapper).fromTickets(performance, tickets);
        verify(renderer).render(model);
    }
}
