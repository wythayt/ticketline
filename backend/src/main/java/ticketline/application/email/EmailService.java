package ticketline.application.email;

import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;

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

    void sendPasswordResetMail(User user, PasswordResetToken token);

    void sendPasswordResetAdminMail(User user, PasswordResetToken token);

    void sendLockedAccountMail(User user);

    void sendAdminLockNotificationMail(User user);

    void sendLoginLockNotificationMail(User user);

    void sendAdminSecurityAlert(String subject, String text, List<String> additionalRecipients);

    void sendUnlockConfirmationMail(User user);

    void sendUnlockNotLockedMail(User user);

    void sendUnlockAlreadyOpenRequestMail(User user);

    void sendActivationPendingAdminMail(User user, PasswordResetToken token);

    void sendAccountBecameLocked(User user);
}
