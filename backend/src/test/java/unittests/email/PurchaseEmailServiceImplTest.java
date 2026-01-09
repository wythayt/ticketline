package unittests.email;

import org.junit.jupiter.api.Test;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.application.email.PurchaseEmailServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PurchaseEmailServiceImplTest {

    private final EmailService emailService = mock(EmailService.class);

    private final PurchaseEmailServiceImpl service =
        new PurchaseEmailServiceImpl(emailService);

    @Test
    void sendPurchaseEmail_withTicket_attachesInvoiceAndTicket() {

        byte[] invoicePdf = new byte[]{1, 2, 3};
        byte[] ticketPdf = new byte[]{4, 5, 6};

        service.sendPurchaseEmail(
            "user@test.com",
            invoicePdf,
            ticketPdf
        );

        verify(emailService).sendEmail(
            eq("user@test.com"),
            eq("Your tickets and invoice"),
            contains("ticket"),
            argThat(attachments -> {
                @SuppressWarnings("unchecked")
                List<EmailAttachment> list = (List<EmailAttachment>) attachments;

                assertThat(list).hasSize(2);

                assertThat(list.get(0).getFilename()).isEqualTo("invoice.pdf");
                assertThat(list.get(0).getContentType()).isEqualTo("application/pdf");
                assertThat(list.get(0).getContent()).isEqualTo(invoicePdf);

                assertThat(list.get(1).getFilename()).isEqualTo("ticket.pdf");
                assertThat(list.get(1).getContentType()).isEqualTo("application/pdf");
                assertThat(list.get(1).getContent()).isEqualTo(ticketPdf);

                return true;
            })
        );
    }

    @Test
    void sendPurchaseEmail_withoutTicket_attachesOnlyInvoice() {

        byte[] invoicePdf = new byte[]{1, 2, 3};

        service.sendPurchaseEmail(
            "user@test.com",
            invoicePdf,
            null
        );

        verify(emailService).sendEmail(
            eq("user@test.com"),
            eq("Your invoice"),
            contains("invoice"),
            argThat(attachments -> {
                @SuppressWarnings("unchecked")
                List<EmailAttachment> list = (List<EmailAttachment>) attachments;

                assertThat(list).hasSize(1);

                assertThat(list.getFirst().getFilename()).isEqualTo("invoice.pdf");
                assertThat(list.getFirst().getContentType()).isEqualTo("application/pdf");
                assertThat(list.getFirst().getContent()).isEqualTo(invoicePdf);

                return true;
            })
        );
    }
}
