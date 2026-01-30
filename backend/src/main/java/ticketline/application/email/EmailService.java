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

    /**
     * Sends an email containing a password reset link.
     *
     * @param user  the user requesting reset
     * @param token the associated reset token
     */
    void sendPasswordResetMail(User user, PasswordResetToken token);

    /**
     * Sends a password reset email to the user with the provided token after unlocking.
     *
     * @param user  the user for whom the password reset is requested
     * @param token the password reset token
     */
    void sendPasswordResetAdminMail(User user, PasswordResetToken token);

    /**
     * Sends an email notifying the user that their account is locked and reset
     * through forgot password is impossible.
     *
     * @param user the user whose account is locked
     */
    void sendLockedAccountMail(User user);

    /**
     * Sends an email notifying the user that their account has been locked by admin.
     *
     * @param user the user whose account has been locked
     */
    void sendAdminLockNotificationMail(User user);

    /**
     * Sends an email notifying the user that their account has been locked due to
     * too many failed login attempts.
     *
     * @param user the user whose account has been locked
     */
    void sendLoginLockNotificationMail(User user);

    /**
     * Sends a security alert email to the admin with optional additional recipients.
     *
     * @param subject              email subject
     * @param text                 email body text (plain text)
     * @param additionalRecipients list of additional recipient email addresses; may be empty
     */
    void sendAdminSecurityAlert(String subject, String text, List<String> additionalRecipients);

    /**
     * Sends an email confirming that the account has been unlocked.
     *
     * @param user the user whose account has been unlocked
     */
    void sendUnlockConfirmationMail(User user);

    /**
     * Sends an email notifying that the account is not locked.
     *
     * @param user the user whose account is not locked
     */
    void sendUnlockNotLockedMail(User user);

    /**
     * Sends an email notifying that the unlock-request is already open.
     *
     * @param user the user whose unlock-request is already open
     */
    void sendUnlockAlreadyOpenRequestMail(User user);

    /**
     * Sends an account activation pending notification email to the admin.
     *
     * @param user  the user whose account activation is pending
     * @param token the activation token
     */
    void sendActivationPendingAdminMail(User user, PasswordResetToken token);

    /**
     * Sends an account locked notification email to the user.
     *
     * @param user the user whose account has become locked
     */
    void sendAccountBecameLocked(User user);
}
