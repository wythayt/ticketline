package unittests.email;

import org.junit.jupiter.api.Test;
import ticketline.application.email.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PurchaseEmailServiceImplTest {

    private final EmailService emailService = mock(EmailService.class);

    private final PurchaseEmailServiceImpl service =
        new PurchaseEmailServiceImpl(emailService);

    @Test
    void sendPurchaseEmail_withTicket_attachesReceiptAndTicket() {

        byte[] receiptPdf = new byte[]{1, 2, 3};
        byte[] ticketPdf = new byte[]{4, 5, 6};

        service.sendPurchaseEmail(
            "user@test.com",
            receiptPdf,
            ticketPdf
        );

        verify(emailService).sendEmail(
            eq("user@test.com"),
            eq("Your tickets and receipt"),
            contains("ticket"),
            argThat(attachments -> {
                List<EmailAttachment> list = (List<EmailAttachment>) attachments;

                assertThat(list).hasSize(2);
                assertThat(list.get(0).getFilename()).isEqualTo("receipt.pdf");
                assertThat(list.get(1).getFilename()).isEqualTo("ticket.pdf");

                return true;
            })
        );
    }

    @Test
    void sendPurchaseEmail_withoutTicket_attachesOnlyReceipt() {

        byte[] receiptPdf = new byte[]{1, 2, 3};

        service.sendPurchaseEmail(
            "user@test.com",
            receiptPdf,
            null
        );

        verify(emailService).sendEmail(
            eq("user@test.com"),
            eq("Your receipt"),
            contains("receipt"),
            argThat(attachments -> {
                List<EmailAttachment> list = (List<EmailAttachment>) attachments;

                assertThat(list).hasSize(1);
                assertThat(list.getFirst().getFilename()).isEqualTo("receipt.pdf");

                return true;
            })
        );
    }
}
