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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * SMTP-based implementation of {@link EmailService} using Jakarta Mail.
 * <p>
 * Sends plain-text emails with optional attachments (e.g., tickets, invoices).
 */
@Service
public class EmailServiceImpl implements EmailService {
    private final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final Session mailSession;
    private final MailProperties mailProperties;

    /**
     * Creates the email service with a preconfigured mail session and SMTP properties.
     *
     * @param mailSession    configured Jakarta Mail session
     * @param mailProperties mail credentials/settings (e.g., username)
     */
    public EmailServiceImpl(Session mailSession, MailProperties mailProperties) {
        this.mailSession = mailSession;
        this.mailProperties = mailProperties;
    }

    /**
     * Sends a plain-text email with optional file attachments.
     *
     * @param to          recipient email address
     * @param subject     email subject
     * @param text        message body (plain text)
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
        String to = user.getEmail();
        String subject = "Password reset request";

        // Decide base URL at runtime
        String baseUrl;
        String kubeHost = System.getenv("KUBERNETES_SERVICE_HOST");
        if (kubeHost != null && !kubeHost.isBlank()) {
            // running in k8s
            baseUrl = "https://25ws-se-pr-inso-04-lmwdubcm3zjecnnwpm6it.apps.student.inso-w.at";
        } else {
            // local dev
            baseUrl = "http://localhost:4200";
        }

        // normalize (no trailing slash)
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        String resetLink = baseUrl + "/#/reset-password?token=" + token.getToken();

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            We received a request to reset the password for your Ticketline account.

            To set a new password, please use the following link:
            %s

            If you did not request this change, you can safely ignore this email.

            Best regards,
            Ticketline Support
            """.formatted(greeting, resetLink);

        log.info("Sending password reset email to user id={}, email={} with link {}",
            user.getId(), to, resetLink);

        sendEmail(to, subject, body, List.of());
    }

    @Override
    public void sendLockedAccountMail(User user) {
        String to = user.getEmail();
        String subject = "Your Ticketline account is locked";

        // Decide base URL at runtime (no profiles)
        String baseUrl;
        String kubeHost = System.getenv("KUBERNETES_SERVICE_HOST");
        if (kubeHost != null && !kubeHost.isBlank()) {
            // Running on Kubernetes
            baseUrl = "https://25ws-se-pr-inso-04-lmwdubcm3zjecnnwpm6it.apps.student.inso-w.at";
        } else {
            // Local dev
            baseUrl = "http://localhost:4200";
        }

        // Normalize: remove trailing slash if present
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        // Append unlock request page (hash route)
        String unlockLink = baseUrl + "/#/unlock-request";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            A password reset was requested for your Ticketline account, but the account is currently LOCKED.

            For your security, we cannot issue a password reset token while the account is locked.
            If you believe this is a mistake, please request account unlocking using the link below:

            %s

            If you did not request the password reset, you can ignore this email.

            Best regards,
            Ticketline Support
            """.formatted(greeting, unlockLink);

        log.info(
            "Sending locked account notification email to user id={}, email={} with unlock-link={}",
            user.getId(), to, unlockLink
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }
}
