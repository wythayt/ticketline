package ticketline.application.impl;

import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.application.PurchaseEmailService;

import java.util.List;

/**
 * Default implementation of {@link PurchaseEmailService}.
 *
 * Sends a purchase confirmation email with both receipt and ticket PDFs attached.
 */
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
        EmailAttachment receiptAttachment =
            new EmailAttachment(
                "receipt.pdf",
                receiptPdf,
                "application/pdf"
            );

        EmailAttachment ticketAttachment =
            new EmailAttachment(
                "ticket.pdf",
                ticketPdf,
                "application/pdf"
            );

        emailService.sendEmail(
            email,
            "Your ticket and receipt",
            "Thank you for your purchase. Your ticket and receipt are attached.",
            List.of(receiptAttachment, ticketAttachment)
        );
    }
}
