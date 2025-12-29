package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.application.pdf.TicketPdfMapper;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.ticket.TicketQrPayloadFactory;
import ticketline.application.ticket.TicketQrService;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TicketPdfMapperTest {

    @Test
    void maps_seated_ticket_correctly_and_includes_qr() {

        // deps
        TicketQrPayloadFactory payloadFactory = mock(TicketQrPayloadFactory.class);
        TicketQrService qrService = mock(TicketQrService.class);

        TicketPdfMapper mapper = new TicketPdfMapper(payloadFactory, qrService);

        // given
        Performance performance = mock(Performance.class);
        when(performance.getDate()).thenReturn(LocalDate.of(2025, 5, 10));
        when(performance.getTime()).thenReturn(LocalTime.of(19, 30));
        when(performance.getVenue()).thenReturn("Vienna State Opera");
        when(performance.getPerformanceId()).thenReturn(10L);

        var event = mock(ticketline.domain.model.Event.class);
        when(event.getTitle()).thenReturn("La Traviata");
        when(performance.getEvent()).thenReturn(event);

        Ticket ticket = mock(Ticket.class);
        when(ticket.getTicketNumber()).thenReturn("TICKET-001");
        when(ticket.getVenueType()).thenReturn(VenueType.SEATED);
        when(ticket.getRowNumber()).thenReturn(1);
        when(ticket.getSeatNumber()).thenReturn(10);
        when(ticket.getPrice()).thenReturn(49.90);
        when(ticket.getTicketId()).thenReturn(99L);

        // qr payload + bytes
        TicketQrPayloadDto payload = new TicketQrPayloadDto();
        payload.display = "Row 1, Seat 10";

        when(payloadFactory.forSeated(99L, 10L, 1, 10)).thenReturn(payload);
        when(qrService.generateQrPng(payload)).thenReturn(new byte[]{1, 2, 3});

        // when
        TicketPdfModel model = mapper.fromTickets(performance, List.of(ticket));

        // then
        assertThat(model.eventName()).isEqualTo("La Traviata");
        assertThat(model.venueName()).isEqualTo("Vienna State Opera");
        assertThat(model.performanceDateTime())
            .isEqualTo(LocalDateTime.of(2025, 5, 10, 19, 30));

        assertThat(model.tickets()).hasSize(1);

        TicketPdfModel.TicketLine line = model.tickets().getFirst();
        assertThat(line.ticketNumber()).isEqualTo("TICKET-001");
        assertThat(line.seatOrSector()).isEqualTo("Row 1, Seat 10");
        assertThat(line.qrPngBytes()).containsExactly(1, 2, 3);

        verify(payloadFactory).forSeated(99L, 10L, 1, 10);
        verify(qrService).generateQrPng(payload);
        verifyNoMoreInteractions(payloadFactory, qrService);
    }
}
