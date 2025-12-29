package unittests.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.application.ticket.TicketQrService;
import ticketline.infrastructure.qrCode.QrCodeGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TicketQrServiceTest {

    @Test
    void generateQrPng_serializes_payload_and_calls_generator() throws Exception {
        ObjectMapper mapper = mock(ObjectMapper.class);
        QrCodeGenerator generator = mock(QrCodeGenerator.class);

        TicketQrService service = new TicketQrService(mapper, generator);

        TicketQrPayloadDto payload = new TicketQrPayloadDto();
        payload.ticketId = 1L;

        when(mapper.writeValueAsString(payload)).thenReturn("{\"ticketId\":1}");
        byte[] png = new byte[] {9, 9, 9};
        when(generator.toPngBytes("{\"ticketId\":1}", 280)).thenReturn(png);

        byte[] out = service.generateQrPng(payload);

        assertThat(out).isSameAs(png);
        verify(mapper).writeValueAsString(payload);
        verify(generator).toPngBytes("{\"ticketId\":1}", 280);
        verifyNoMoreInteractions(mapper, generator);
    }

    @Test
    void generateQrPng_wraps_serialization_exception() throws Exception {
        ObjectMapper mapper = mock(ObjectMapper.class);
        QrCodeGenerator generator = mock(QrCodeGenerator.class);

        TicketQrService service = new TicketQrService(mapper, generator);

        TicketQrPayloadDto payload = new TicketQrPayloadDto();

        when(mapper.writeValueAsString(payload)).thenThrow(new RuntimeException("boom"));

        assertThatThrownBy(() -> service.generateQrPng(payload))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Failed to serialize QR payload")
            .hasCauseInstanceOf(RuntimeException.class);

        verify(mapper).writeValueAsString(payload);
        verifyNoInteractions(generator);
    }
}
