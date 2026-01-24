package ticketline.application.auth.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetTokenValidatorImpl implements PasswordResetTokenValidator {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetTokenValidatorImpl.class);

    @Override
    public void validate(String token) {
        if (token == null) {
            log.warn("Password reset requested with null token");
            throw new IllegalArgumentException("Invalid reset token");
        }

        String trimmed = token.trim();

        // generator produces URL-safe Base64 with 43 chars.
        // Require at least 10 chars and URL-safe charset so that obvious junk like "t" fails early.
        if (trimmed.length() < 10 || !trimmed.matches("[A-Za-z0-9_-]+")) {
            log.warn("Password reset requested with invalid token format: '{}'", token);
            throw new IllegalArgumentException("Invalid reset token");
        }
    }
}
