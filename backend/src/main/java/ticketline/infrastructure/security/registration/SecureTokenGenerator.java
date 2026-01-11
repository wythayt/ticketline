package ticketline.infrastructure.security.registration;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Generates cryptographically secure tokens for password resets.
 */
@Component
public class SecureTokenGenerator {
    private final SecureRandom secureRandom = new SecureRandom();
    /**
     * Generates a 32-byte secure token encoded as URL-safe Base64.
     *
     * @return secure token string
     */
    public String generateToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);
    }
}