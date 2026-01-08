package unittests.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.application.pdf.TicketPdfMapper;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.ticket.TicketQrService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TicketPdfMapperTest {

    @Test
    void maps_ticket_correctly_and_includes_qr() {
        // deps
        TicketQrService qrService = mock(TicketQrService.class);
        ObjectMapper objectMapper = new ObjectMapper();

        TicketPdfMapper mapper = new TicketPdfMapper(qrService, objectMapper);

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

        // QR bytes stub
        when(qrService.generateQrPng(anyString())).thenReturn(new byte[]{1, 2, 3});

        // when
        TicketPdfModel model = mapper.fromTickets(performance, List.of(ticket));

        // then: model mapping
        assertThat(model.eventName()).isEqualTo("La Traviata");
        assertThat(model.venueName()).isEqualTo("Vienna State Opera");
        assertThat(model.performanceDateTime())
            .isEqualTo(LocalDateTime.of(2025, 5, 10, 19, 30));

        assertThat(model.tickets()).hasSize(1);

        TicketPdfModel.TicketLine line = model.tickets().getFirst();
        assertThat(line.ticketNumber()).isEqualTo("TCK-00000001");
        assertThat(line.qrPngBytes()).containsExactly(1, 2, 3);

        // and: QR generation called with JSON that contains expected fields
        var jsonCaptor = ArgumentCaptor.forClass(String.class);
        verify(qrService).generateQrPng(jsonCaptor.capture());
        verifyNoMoreInteractions(qrService);

        String qrJson = jsonCaptor.getValue();

        assertThat(qrJson).contains("\"ticketNumber\":\"TCK-00000001\"");
        assertThat(qrJson).contains("\"eventTitle\":\"La Traviata\"");
        assertThat(qrJson).contains("\"venue\":\"Vienna State Opera\"");
        assertThat(qrJson).contains("\"place\":\"Row 1, Seat 10\"");
        assertThat(qrJson).contains("\"eventDateTime\":\"2025-05-10T19:30\"");
    }
}
