package unittests.email;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.application.impl.PurchaseEmailServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PurchaseEmailServiceImplTest {

    @Test
    void sendPurchaseEmail_shouldSendEmailWithReceiptAndTicket() {
        // given
        EmailService emailService = mock(EmailService.class);
        PurchaseEmailServiceImpl service =
            new PurchaseEmailServiceImpl(emailService);

        byte[] receiptPdf = new byte[] {1, 2, 3};
        byte[] ticketPdf = new byte[] {4, 5, 6};

        // when
        service.sendPurchaseEmail(
            "user@test.com",
            receiptPdf,
            ticketPdf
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

        assertThat(attachments).hasSize(2);
        assertThat(attachments)
            .extracting(EmailAttachment::getFilename)
            .containsExactlyInAnyOrder("receipt.pdf", "ticket.pdf");
    }
}
