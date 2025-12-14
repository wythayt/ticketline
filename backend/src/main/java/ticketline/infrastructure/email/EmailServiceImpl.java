package ticketline.infrastructure.email;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.springframework.stereotype.Service;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;

import java.util.List;

/**
 * Infrastructure-level email service implementation.
 *
 * Sends emails via SMTP using Jakarta Mail.
 * Supports plain-text messages with optional file attachments
 * such as tickets and invoices.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private final Session mailSession;
    private final MailProperties mailProperties;

    public EmailServiceImpl(Session mailSession, MailProperties mailProperties) {
        this.mailSession = mailSession;
        this.mailProperties = mailProperties;
    }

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
            message.setRecipients(Message.RecipientType.TO, to);
            message.setSubject(subject);

            Multipart multipart = new MimeMultipart();

            //body of the email
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(text);
            multipart.addBodyPart(textPart);

            //attachments in email
            for (EmailAttachment attachment : attachments) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.setFileName(attachment.getFilename());
                attachmentPart.setContent(
                    attachment.getContent(),
                    attachment.getContentType()
                );
                multipart.addBodyPart(attachmentPart);
            }

            message.setContent(multipart);

            Transport.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
