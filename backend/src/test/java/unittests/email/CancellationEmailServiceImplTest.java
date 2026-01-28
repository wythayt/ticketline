package unittests.email;

import org.junit.jupiter.api.Test;
import ticketline.application.email.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CancellationEmailServiceImplTest {

    private final EmailService emailService = mock(EmailService.class);

    private final CancellationEmailServiceImpl service =
        new CancellationEmailServiceImpl(emailService);

    @Test
    void sendCancellationEmail_attachesCancellationInvoice() {

        byte[] cancellationPdf = new byte[]{9, 9, 9};

        service.sendCancellationEmail(
            "user@test.com",
            cancellationPdf
        );

        verify(emailService).sendEmail(
            eq("user@test.com"),
            eq("Your ticket cancellation"),
            contains("cancelled"),
            argThat(attachments -> {
                List<EmailAttachment> list = (List<EmailAttachment>) attachments;

                assertThat(list).hasSize(1);
                assertThat(list.getFirst().getFilename())
                    .isEqualTo("cancellation-invoice.pdf");


                return true;
            })
        );
    }
}
