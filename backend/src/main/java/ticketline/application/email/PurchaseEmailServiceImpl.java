package ticketline.application.email;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Application-level service responsible for sending purchase confirmation emails.
 *
 * This service assembles email content and attachments for a completed purchase
 * and delegates the actual sending to {@link EmailService}.
 *
 * Depending on the purchase context, the email may contain:
 * - a receipt PDF only
 * - a receipt PDF together with one or more ticket PDFs
 */
@Service
public class PurchaseEmailServiceImpl implements PurchaseEmailService {

    private final EmailService emailService;

    public PurchaseEmailServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendPurchaseEmail(
        String email,
        byte[] receiptPdf,
        byte[] ticketPdf
    ) {
        List<EmailAttachment> attachments = new ArrayList<>();

        // receipt is always attached
        attachments.add(new EmailAttachment(
            "receipt.pdf",
            receiptPdf,
            "application/pdf"
        ));

        boolean hasTicket = ticketPdf != null && ticketPdf.length > 0;

        if (hasTicket) {
            attachments.add(new EmailAttachment(
                "ticket.pdf",
                ticketPdf,
                "application/pdf"
            ));
        }

        String subject = hasTicket
            ? "Your tickets and receipt"
            : "Your receipt";

        String body = hasTicket
            ? """
              Thank you for your purchase!

              Your receipt and ticket(s) are attached to this email.
              Please present your ticket at the venue entrance.

              We wish you a great experience!
              """
            : """
              Thank you for your purchase!

              Your receipt is attached to this email.

              We wish you a great experience!
              """;

        emailService.sendEmail(
            email,
            subject,
            body,
            attachments
        );
    }
}
