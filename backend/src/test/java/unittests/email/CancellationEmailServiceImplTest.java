package unittests.email;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.application.email.CancellationEmailServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CancellationEmailServiceImplTest {

    @Test
    void sendCancellationEmail_shouldSendEmailWithCancellationPdfOnly() {
        // given
        EmailService emailService = mock(EmailService.class);
        CancellationEmailServiceImpl service =
            new CancellationEmailServiceImpl(emailService);

        byte[] cancellationPdf = new byte[] {9, 9, 9};

        // when
        service.sendCancellationEmail(
            "user@test.com",
            cancellationPdf
        );

        // then
        ArgumentCaptor<List<EmailAttachment>> attachmentsCaptor =
            ArgumentCaptor.forClass(List.class);

        verify(emailService).sendEmail(
            eq("user@test.com"),
            anyString(),
            anyString(),
            attachmentsCaptor.capture()
        );

        List<EmailAttachment> attachments = attachmentsCaptor.getValue();

        assertThat(attachments).hasSize(1);
        assertThat(attachments.get(0).getFilename())
            .isEqualTo("cancellation.pdf");
    }
}
