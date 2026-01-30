package ticketline.application.auth.validation;

/**
 * Validator for password reset tokens.
 */
public interface PasswordResetTokenValidator {

    /**
     * Validates the provided password reset token.
     *
     * @param token the password reset token to validate
     * @throws IllegalArgumentException if the token is invalid or expired
     */
    void validate(String token);
}