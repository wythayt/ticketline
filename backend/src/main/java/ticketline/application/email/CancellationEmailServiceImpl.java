package ticketline.application.email;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Default implementation of {@link CancellationEmailService}.
 *
 * Sends a cancellation confirmation email with the cancellation document attached.
 */
@Service
public class CancellationEmailServiceImpl implements CancellationEmailService {

    private final EmailService emailService;

    public CancellationEmailServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendCancellationEmail(
        String email,
        byte[] cancellationPdf
    ) {
        EmailAttachment cancellationAttachment =
            new EmailAttachment(
                "cancellation.pdf",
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

        emailService.sendEmail(
            email,
            subject,
            body,
            List.of(cancellationAttachment)
        );
    }
}