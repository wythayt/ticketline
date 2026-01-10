package ticketline.infrastructure.email;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.stereotype.Service;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * SMTP-based implementation of {@link EmailService} using Jakarta Mail.
 *
 * Sends plain-text emails with optional attachments (e.g., tickets, invoices).
 */
@Service
public class EmailServiceImpl implements EmailService {

    private final Session mailSession;
    private final MailProperties mailProperties;

    /**
     * Creates the email service with a preconfigured mail session and SMTP properties.
     *
     * @param mailSession configured Jakarta Mail session
     * @param mailProperties mail credentials/settings (e.g., username)
     */
    public EmailServiceImpl(Session mailSession, MailProperties mailProperties) {
        this.mailSession = mailSession;
        this.mailProperties = mailProperties;
    }

    /**
     * Sends a plain-text email with optional file attachments.
     *
     * @param to recipient email address
     * @param subject email subject
     * @param text message body (plain text)
     * @param attachments optional attachments; may be {@code null}
     * @throws RuntimeException if message construction or SMTP sending fails
     */
    @Override
    public void sendEmail(
        String to,
        String subject,
        String text,
        List<EmailAttachment> attachments
    ) {
        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress(mailProperties.getUsername()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject, StandardCharsets.UTF_8.name());

            Multipart multipart = new MimeMultipart();

            // Plain-text body
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(text, StandardCharsets.UTF_8.name());
            multipart.addBodyPart(textPart);

            // Optional attachments
            if (attachments != null) {
                for (EmailAttachment attachment : attachments) {
                    if (attachment == null) continue;

                    MimeBodyPart attachmentPart = new MimeBodyPart();
                    attachmentPart.setFileName(attachment.getFilename());

                    byte[] content = attachment.getContent();
                    String contentType = attachment.getContentType();

                    DataSource ds = new ByteArrayDataSource(content, contentType);
                    attachmentPart.setDataHandler(new DataHandler(ds));
                    attachmentPart.setDisposition(MimeBodyPart.ATTACHMENT);

                    multipart.addBodyPart(attachmentPart);
                }
            }

            message.setContent(multipart);
            Transport.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Sends an email containing a password reset link.
     *
     * @param user  the user requesting reset
     * @param token the associated reset token
     */
    @Override
    public void sendPasswordResetMail(User user, PasswordResetToken token) {
        // TODO
    }
}
