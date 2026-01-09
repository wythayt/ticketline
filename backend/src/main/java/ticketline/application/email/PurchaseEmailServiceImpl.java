package ticketline.application.email;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Application service for sending purchase confirmation emails.
 *
 * Assembles email subject, body and attachments, then delegates
 * delivery to {@link EmailService}.
 */
@Service
public class PurchaseEmailServiceImpl implements PurchaseEmailService {

    private final EmailService emailService;

    /**
     * Creates the service with the underlying email sender.
     *
     * @param emailService email delivery service
     */
    public PurchaseEmailServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Sends a purchase confirmation email.
     *
     * @param email recipient email address
     * @param receiptPdf invoice PDF (required)
     * @param ticketPdf ticket PDF (optional)
     * @throws IllegalArgumentException if required parameters are missing
     */
    @Override
    public void sendPurchaseEmail(
        String email,
        byte[] receiptPdf,
        byte[] ticketPdf
    ) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        if (receiptPdf == null || receiptPdf.length == 0) {
            throw new IllegalArgumentException("receiptPdf is required");
        }

        List<EmailAttachment> attachments = new ArrayList<>();

        attachments.add(new EmailAttachment(
            "invoice.pdf",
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
            ? "Your tickets and invoice"
            : "Your invoice";

        String body = hasTicket
            ? """
              Thank you for your purchase!

              Your invoice and ticket(s) are attached to this email.
              Please present your ticket at the venue entrance.

              We wish you a great experience!
              """
            : """
              Thank you for your purchase!

              Your invoice is attached to this email.

              We wish you a great experience!
              """;

        emailService.sendEmail(email, subject, body, attachments);
    }
}
