package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.pdf.TicketPdfRenderer;
import ticketline.application.pdf.TicketPdfService;
import ticketline.infrastructure.pdf.OpenPdfTicketPdfRenderer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TicketPdfServiceTest {

    private final TicketPdfRenderer renderer = mock(TicketPdfRenderer.class);

    private final TicketPdfService service =
        new TicketPdfService(renderer);

    @Test
    void generate_ticket_pdf_writes_file_to_target() throws Exception {

        // given
        byte[] fakePdf = "PDF".getBytes();

        when(renderer.render(any(TicketPdfModel.class)))
            .thenReturn(fakePdf);

        // when
        byte[] pdf = service.generate(
            UUID.fromString("00000000-0000-0000-0000-000000000001")
        );

        // then
        Path path = Paths.get("target/pdf-tests/ticket.pdf");
        Files.write(path, pdf);


        assertThat(pdf).isNotEmpty();
        assertThat(pdf).isEqualTo(fakePdf);

        verify(renderer).render(any(TicketPdfModel.class));
    }


    @Test
    void generate_real_ticket_pdf_and_save() throws Exception {

        TicketPdfRenderer renderer = new OpenPdfTicketPdfRenderer();
        TicketPdfService service = new TicketPdfService(renderer);

        byte[] pdf = service.generate(UUID.randomUUID());

        Path path = Paths.get("target/pdf-tests/ticket.pdf");
        Files.write(path, pdf);

        assertThat(pdf).isNotEmpty();
    }

}
