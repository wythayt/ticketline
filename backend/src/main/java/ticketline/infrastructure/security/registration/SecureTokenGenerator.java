package ticketline.infrastructure.security.registration;

import org.springframework.stereotype.Component;

/**
 * Generates cryptographically secure tokens for password resets.
 */
@Component
public class SecureTokenGenerator {
    /**
     * Generates a 32-byte secure token encoded as URL-safe Base64.
     *
     * @return secure token string
     */
    public String generateToken() {
        // TODO
        return "";
    }
}