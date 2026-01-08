package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.application.ticket.TicketQrService;
import ticketline.infrastructure.qrCode.QrCodeGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link TicketQrService}.
 */
class TicketQrServiceTest {

    @Test
    void generateQrPng_delegates_to_qr_code_generator() {

        QrCodeGenerator generator = mock(QrCodeGenerator.class);
        TicketQrService service = new TicketQrService(generator);

        String text = "{\"ticketNumber\":\"TCK-00000001\"}";
        byte[] png = new byte[] {9, 9, 9};

        when(generator.toPngBytes(text, 300)).thenReturn(png);

        byte[] out = service.generateQrPng(text);

        assertThat(out).isSameAs(png);

        verify(generator).toPngBytes(text, 300);
        verifyNoMoreInteractions(generator);
    }

    @Test
    void generateQrPng_wraps_generator_exception() {

        QrCodeGenerator generator = mock(QrCodeGenerator.class);
        TicketQrService service = new TicketQrService(generator);

        String text = "{\"ticketNumber\":\"TCK-ERROR\"}";

        when(generator.toPngBytes(text, 300))
            .thenThrow(new RuntimeException("boom"));

        assertThatThrownBy(() -> service.generateQrPng(text))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Failed to generate QR")
            .hasCauseInstanceOf(RuntimeException.class);

        verify(generator).toPngBytes(text, 300);
        verifyNoMoreInteractions(generator);
    }

}
