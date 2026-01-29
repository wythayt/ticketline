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
import ticketline.domain.repository.UserRepository;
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
    private final UserRepository userRepository;

    /**
     * Creates the email service with a preconfigured mail session and SMTP properties.
     *
     * @param mailSession    configured Jakarta Mail session
     * @param mailProperties mail credentials/settings (e.g., username)
     */
    public EmailServiceImpl(Session mailSession, MailProperties mailProperties, UserRepository userRepository) {
        this.mailSession = mailSession;
        this.mailProperties = mailProperties;
        this.userRepository = userRepository;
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
    public void sendPasswordResetAdminMail(User user, PasswordResetToken token) {
        String to = user.getEmail();
        String subject = "Your account has been unlocked – password reset required";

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

            We’re happy to inform you that your account has been successfully unlocked.

            For security reasons, you are required to reset your password before accessing your account. Please use the link below to set a new password:

            %s

            This link is valid for a limited time.

            Best regards,
            Ticketline Support
            """.formatted(greeting, resetLink);

        log.info("Sending admin initiated password reset email due to unlock-request to user id={}, email={} with link {}",
            user.getId(), to, resetLink);

        sendEmail(to, subject, body, List.of());
    }

    @Override
    public void sendLockedAccountMail(User user) {
        String to = user.getEmail();
        String subject = "Your Ticketline account is locked";

        String unlockLink = resolveBaseUrl() + "/#/unlock-request";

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

    @Override
    public void sendAdminLockNotificationMail(User user) {
        String to = user.getEmail();
        String subject = "Your Ticketline account has been locked";
        String unlockLink = resolveBaseUrl() + "/#/unlock-request";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            Your Ticketline account has been locked by an administrator.

            If you believe this is a mistake, please submit an unlock request using the link below:

            %s

            Best regards,
            Ticketline Support
            """.formatted(greeting, unlockLink);

        log.info(
            "Sending admin lock notification email to user id={}, email={} with unlock-link={}",
            user.getId(), to, unlockLink
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    @Override
    public void sendLoginLockNotificationMail(User user) {
        String to = user.getEmail();
        String subject = "Your Ticketline account is locked";
        String unlockLink = resolveBaseUrl() + "/#/unlock-request";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            Your Ticketline account has been locked due to too many failed login attempts.

            If this was you, you can request an unlock here:

            %s

            If you did not attempt to log in, we recommend changing your password once the account is unlocked.

            Best regards,
            Ticketline Support
            """.formatted(greeting, unlockLink);

        log.info(
            "Sending login lock notification email to user id={}, email={} with unlock-link={}",
            user.getId(), to, unlockLink
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    @Override
    public void sendAdminSecurityAlert(String subject, String text, List<String> additionalRecipients) {
        java.util.Set<String> recipients = new java.util.LinkedHashSet<>();

        if (additionalRecipients != null) {
            for (String r : additionalRecipients) {
                if (r != null && !r.isBlank()) recipients.add(r.trim());
            }
        }

        try {
            userRepository.findByRoleIgnoreCase("ADMIN").forEach(u -> {
                if (u != null && u.getEmail() != null && !u.getEmail().isBlank()) {
                    recipients.add(u.getEmail().trim());
                }
            });
            userRepository.findByRoleIgnoreCase("ROLE_ADMIN").forEach(u -> {
                if (u != null && u.getEmail() != null && !u.getEmail().isBlank()) {
                    recipients.add(u.getEmail().trim());
                }
            });
        } catch (RuntimeException ex) {
            log.warn("Failed to load admin recipients for security alert", ex);
        }

        if (recipients.isEmpty()) {
            log.warn("Admin security alert skipped: no recipients");
            return;
        }

        log.info("Admin security alert recipients={}", recipients);
        recipients.forEach(to -> {
            try {
                sendEmail(to, subject, text, Collections.emptyList());
            } catch (RuntimeException ex) {
                log.warn("Failed to send admin security alert to {}", to, ex);
            }
        });
    }

    @Override
    public void sendUnlockConfirmationMail(User user) {
        String to = user.getEmail();
        String subject = "Your account unlock request is being processed";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            Thank you for contacting us.

            We have received your request to unlock your account. Your request has been successfully submitted and is currently under review by our team.

            Please note that the verification process may take some time. We kindly ask you to wait for further instructions.

            Thank you for your patience and understanding.

            Best regards,
            Ticketline Support
            """.formatted(greeting);

        log.info(
            "Sending locked account confirmation email about unlock-request to user id={}, email={}",
            user.getId(), to
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    @Override
    public void sendUnlockNotLockedMail(User user) {
        String to = user.getEmail();
        String subject = "Your account unlock request – no action required";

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
        String loginLink = baseUrl + "/#/login";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            Thank you for contacting us.

            We have reviewed your request and confirmed that your account is not locked. You should be able to access your account without any issues.

            Please use the link below to log in:

            %s

            Best regards,
            Ticketline Support
            """.formatted(greeting, loginLink);

        log.info(
            "Sending not locked account notification email about unlock-request to user id={}, email={} with unlock-link={}",
            user.getId(), to, loginLink
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    @Override
    public void sendUnlockAlreadyOpenRequestMail(User user) {
        String to = user.getEmail();
        String subject = "Your request to unlock your account is still open";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            Thank you for contacting us.

            Our records show that you already have an open request regarding your account access. This request is currently being reviewed by our support team.

            There is no need to submit a new request at this time. Please wait for further updates — we will notify you as soon as there is any progress.

            Thank you for your patience and understanding.

            Best regards,
            Ticketline Support
            """.formatted(greeting);

        log.info(
            "Sending email about existing unlock-request to user id={}, email={}",
            user.getId(), to
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    @Override
    public void sendActivationPendingAdminMail(User user, PasswordResetToken token) {
        String to = user.getEmail();
        String subject = "Your account has been created – set your password";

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

            An account has been created for you by an administrator.

            To activate your account and set your password, please use the link below:

            %s

            For security reasons, this link is valid for a limited time. Once your password is set, you will be able to log in and start using your account.

            Best regards,
            Ticketline Support
            """.formatted(greeting, resetLink);

        log.info("Sending admin initiated password reset email due to admin created account to user id={}, email={} with link {}",
            user.getId(), to, resetLink);

        sendEmail(to, subject, body, List.of());
    }

    @Override
    public void sendAccountBecameLocked(User user) {
        String to = user.getEmail();
        String subject = "Your account has been locked";
        String unlockLink = resolveBaseUrl() + "/#/unlock-request";

        String greeting = (user.getFirstName() != null && !user.getFirstName().isBlank())
            ? user.getFirstName()
            : "there";

        String body = """
            Hello %s,

            We would like to inform you that your account has been temporarily locked due to multiple unsuccessful login attempts.

            For security reasons, access to your account has been restricted. If you believe this was a mistake or would like to request an account unlock, please submit the unlock request form using the link below:

            %s

            Once your request is submitted, our team will review it and contact you with further instructions.

            Thank you for your understanding.

            Best regards,
            Ticketline Support
            """.formatted(greeting, unlockLink);

        log.info(
            "Sending locked account message that their account has been locked: to user id={}, email={}, link={}",
            user.getId(), to, unlockLink
        );

        sendEmail(to, subject, body, Collections.emptyList());
    }

    private String resolveBaseUrl() {
        String baseUrl;
        String kubeHost = System.getenv("KUBERNETES_SERVICE_HOST");
        if (kubeHost != null && !kubeHost.isBlank()) {
            baseUrl = "https://25ws-se-pr-inso-04-lmwdubcm3zjecnnwpm6it.apps.student.inso-w.at";
        } else {
            baseUrl = "http://localhost:4200";
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }
}
