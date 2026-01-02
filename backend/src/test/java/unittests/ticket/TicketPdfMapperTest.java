package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.application.pdf.TicketPdfMapper;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.ticket.TicketQrService;
import ticketline.application.ticket.TicketScanUrlBuilder;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TicketPdfMapperTest {

    @Test
    void maps_ticket_correctly_and_includes_qr() {

        // deps
        TicketScanUrlBuilder urlBuilder = mock(TicketScanUrlBuilder.class);
        TicketQrService qrService = mock(TicketQrService.class);

        TicketPdfMapper mapper = new TicketPdfMapper(urlBuilder, qrService);

        // given
        Performance performance = mock(Performance.class);
        when(performance.getDate()).thenReturn(LocalDate.of(2025, 5, 10));
        when(performance.getTime()).thenReturn(LocalTime.of(19, 30));
        when(performance.getVenue()).thenReturn("Vienna State Opera");

        Event event = mock(Event.class);
        when(event.getTitle()).thenReturn("La Traviata");
        when(performance.getEvent()).thenReturn(event);

        Ticket ticket = mock(Ticket.class);
        when(ticket.getTicketNumber()).thenReturn("TCK-00000001");
        when(ticket.getPrice()).thenReturn(49.90);

        // ticket seat data
        when(ticket.getRowNumber()).thenReturn(1);
        when(ticket.getSeatNumber()).thenReturn(10);


        String scanUrl = "http://localhost:8080/scan/TCK-00000001";
        when(urlBuilder.build("TCK-00000001")).thenReturn(scanUrl);
        when(qrService.generateQrPng(scanUrl)).thenReturn(new byte[]{1, 2, 3});

        // when
        TicketPdfModel model = mapper.fromTickets(performance, List.of(ticket));

        // then
        assertThat(model.eventName()).isEqualTo("La Traviata");
        assertThat(model.venueName()).isEqualTo("Vienna State Opera");
        assertThat(model.performanceDateTime())
            .isEqualTo(LocalDateTime.of(2025, 5, 10, 19, 30));

        assertThat(model.tickets()).hasSize(1);

        TicketPdfModel.TicketLine line = model.tickets().getFirst();
        assertThat(line.ticketNumber()).isEqualTo("TCK-00000001");
        assertThat(line.qrPngBytes()).containsExactly(1, 2, 3);

        verify(urlBuilder).build("TCK-00000001");
        verify(qrService).generateQrPng(scanUrl);
        verifyNoMoreInteractions(urlBuilder, qrService);
    }
}
