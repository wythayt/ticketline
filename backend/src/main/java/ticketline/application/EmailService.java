package ticketline.application;

import java.util.List;

/**
 * Service for sending emails (with or without attachments).
 */
public interface EmailService {

    /**
     * Sends a plain-text email.
     */
    void sendEmail(String to, String subject, String text);

    /**
     * Sends an email with multiple attachments.
     *
     * @param to          recipient
     * @param subject     email subject
     * @param text        email body text
     * @param attachments list of attachment objects
     */
    /*void sendEmailWithAttachments(
        String to,
        String subject,
        String text,
        List<EmailAttachment> attachments
    );

     */
}
