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

        // given
        QrCodeGenerator generator = mock(QrCodeGenerator.class);
        TicketQrService service = new TicketQrService(generator);

        String url = "http://localhost:8080/scan/TCK-00000001";
        byte[] png = new byte[] {9, 9, 9};

        when(generator.toPngBytes(url, 300)).thenReturn(png);

        // when
        byte[] out = service.generateQrPng(url);

        // then
        assertThat(out).isSameAs(png);

        verify(generator).toPngBytes(url, 300);
        verifyNoMoreInteractions(generator);
    }

    @Test
    void generateQrPng_wraps_generator_exception() {

        // given
        QrCodeGenerator generator = mock(QrCodeGenerator.class);
        TicketQrService service = new TicketQrService(generator);

        String url = "http://localhost:8080/scan/TCK-ERROR";

        when(generator.toPngBytes(url, 300))
            .thenThrow(new RuntimeException("boom"));

        // then
        assertThatThrownBy(() -> service.generateQrPng(url))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Failed to generate QR")
            .hasCauseInstanceOf(RuntimeException.class);

        verify(generator).toPngBytes(url, 300);
        verifyNoMoreInteractions(generator);
    }
}
