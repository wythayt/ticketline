package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.application.ticket.TicketScanUrlBuilder;
import ticketline.infrastructure.config.properties.TicketScanProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link TicketScanUrlBuilder}.
 *
 * Verifies that a public scan URL is built from properties
 * and the given ticket number.
 */
class TicketScanUrlBuilderTest {

    @Test
    void build_returns_public_scan_url_for_ticket_number() {

        // given
        TicketScanProperties props = mock(TicketScanProperties.class);
        when(props.getPublicBaseUrl()).thenReturn("http://localhost:8080");
        when(props.getPath()).thenReturn("/scan");

        TicketScanUrlBuilder builder = new TicketScanUrlBuilder(props);

        // when
        String url = builder.build("TCK-00000001");

        // then
        assertThat(url).isEqualTo("http://localhost:8080/scan/TCK-00000001");

        verify(props).getPublicBaseUrl();
        verify(props).getPath();
        verifyNoMoreInteractions(props);
    }

    @Test
    void build_handles_trailing_and_leading_slashes() {

        // given
        TicketScanProperties props = mock(TicketScanProperties.class);
        when(props.getPublicBaseUrl()).thenReturn("http://localhost:8080/");
        when(props.getPath()).thenReturn("/scan/");

        TicketScanUrlBuilder builder = new TicketScanUrlBuilder(props);

        // when
        String url = builder.build("TCK-00000002");

        // then
        assertThat(url).isEqualTo("http://localhost:8080/scan/TCK-00000002");

        verify(props).getPublicBaseUrl();
        verify(props).getPath();
        verifyNoMoreInteractions(props);
    }
}
