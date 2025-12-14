package ticketline.application.impl;

import ticketline.application.CancellationEmailService;
import ticketline.application.EmailAttachment;
import ticketline.application.EmailService;

import java.util.List;

/**
 * Default implementation of {@link CancellationEmailService}.
 *
 * Sends a cancellation confirmation email with the cancellation document attached.
 */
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

        emailService.sendEmail(
            email,
            "Your ticket cancellation",
            "Your ticket has been cancelled. The cancellation document is attached.",
            List.of(cancellationAttachment)
        );
    }
}
