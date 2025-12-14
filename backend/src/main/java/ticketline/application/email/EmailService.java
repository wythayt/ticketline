package ticketline.application.email;

import java.util.List;

/**
 * Service for sending emails (with or without attachments).
 */
public interface EmailService {

    /**
     * Sends an email with optional attachments.
     *
     * @param to          recipient email address
     * @param subject     email subject
     * @param text        email body text (plain text)
     * @param attachments list of attachments; may be empty if no attachments are required
     */
    void sendEmail(
        String to,
        String subject,
        String text,
        List<EmailAttachment> attachments
    );
}
