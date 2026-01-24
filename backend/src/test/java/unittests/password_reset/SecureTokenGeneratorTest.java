package unittests.password_reset;

import org.junit.jupiter.api.Test;
import ticketline.infrastructure.security.registration.SecureTokenGenerator;

import static org.assertj.core.api.Assertions.*;

class SecureTokenGeneratorTest {

    @Test
    void generateToken_returnsUrlSafeBase64String() {
        SecureTokenGenerator generator = new SecureTokenGenerator();

        String token = generator.generateToken();

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token).matches("[A-Za-z0-9_-]+");
    }

    @Test
    void generateToken_hasExpectedLength() {
        SecureTokenGenerator generator = new SecureTokenGenerator();

        String token = generator.generateToken();

        // 32 random bytes -> 43 chars in URL-safe Base64
        assertThat(token.length()).isBetween(40, 50);
    }

    @Test
    void generateToken_isRandomBetweenCalls() {
        SecureTokenGenerator generator = new SecureTokenGenerator();

        String t1 = generator.generateToken();
        String t2 = generator.generateToken();
        String t3 = generator.generateToken();

        assertThat(t1).isNotEqualTo(t2);
        assertThat(t1).isNotEqualTo(t3);
        assertThat(t2).isNotEqualTo(t3);
    }
}
