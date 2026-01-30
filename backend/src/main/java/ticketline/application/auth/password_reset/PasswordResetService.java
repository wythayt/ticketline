package ticketline.application.auth.password_reset;

import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;

/**
 * Application service for password-reset logic.
 * <p>
 * Responsible for:
 * <ul>
 *     <li>Creating reset tokens</li>
 *     <li>Sending reset emails</li>
 *     <li>Validating tokens</li>
 *     <li>Applying the new password</li>
 * </ul>
 */
public interface PasswordResetService {
    /**
     * Creates a password reset token and sends an email to the user.
     *
     * @param email the email address requesting a password reset
     * @return acknowledgment DTO
     */
    ForgotPasswordResponseDto requestReset(String email, ResetInitiator initiator);

    /**
     * Resets the user's password using the provided token and new password.
     *
     * @param token       the password reset token
     * @param newPassword the new password to set
     * @return result DTO indicating success or failure
     */
    ResetPasswordResponseDto resetPassword(String token, String newPassword);

    /**
     * Gets the remaining seconds before the token expires.
     *
     * @param token the password reset token
     * @return remaining seconds until expiration
     */
    long getRemainingSeconds(String token);
}
