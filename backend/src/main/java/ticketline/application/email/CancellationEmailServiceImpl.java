package ticketline.application.email;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service for sending cancellation confirmation emails.
 */
@Service
public class CancellationEmailServiceImpl implements CancellationEmailService {

    private final EmailService emailService;

    /**
     * Creates the service with the underlying email sender.
     *
     * @param emailService email delivery service
     */
    public CancellationEmailServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Sends a cancellation confirmation email with the cancellation invoice attached.
     *
     * @param email recipient email address
     * @param cancellationPdf cancellation invoice PDF
     * @throws IllegalArgumentException if required parameters are missing
     */
    @Override
    public void sendCancellationEmail(
        String email,
        byte[] cancellationPdf
    ) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        if (cancellationPdf == null || cancellationPdf.length == 0) {
            throw new IllegalArgumentException("cancellationPdf is required");
        }

        EmailAttachment attachment = new EmailAttachment(
            "cancellation-invoice.pdf",
            cancellationPdf,
            "application/pdf"
        );

        String subject = "Your ticket cancellation";

        String body = """
            Your ticket purchase has been cancelled.

            Please find the cancellation invoice attached to this email.
            This document was generated electronically and is valid without signature.

            If you have any questions, please contact our support.
            """;

        emailService.sendEmail(email, subject, body, List.of(attachment));
    }
}
