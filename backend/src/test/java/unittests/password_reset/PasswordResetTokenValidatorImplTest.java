package unittests.password_reset;

import org.junit.jupiter.api.Test;
import ticketline.application.auth.validation.PasswordResetTokenValidator;
import ticketline.application.auth.validation.PasswordResetTokenValidatorImpl;

import static org.assertj.core.api.Assertions.*;

class PasswordResetTokenValidatorImplTest {

    private final PasswordResetTokenValidator validator = new PasswordResetTokenValidatorImpl();

    @Test
    void validToken_doesNotThrowException() {
        // typical URL-safe base64-ish tokens
        String token1 = "AbCdEf0123_-xyz";
        String token2 = "aVeryLongTokenValue_1234567890";

        assertThatCode(() -> validator.validate(token1))
            .doesNotThrowAnyException();

        assertThatCode(() -> validator.validate(token2))
            .doesNotThrowAnyException();
    }

    @Test
    void nullToken_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> validator.validate(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid reset token");
    }

    @Test
    void tooShortToken_throwsIllegalArgumentException() {
        String token = "t"; // length 1, should be rejected

        assertThatThrownBy(() -> validator.validate(token))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid reset token");
    }

    @Test
    void tokenWithIllegalCharacters_throwsIllegalArgumentException() {
        String token = "abc!def="; // contains '!' and '=' which are not allowed by [A-Za-z0-9_-]+

        assertThatThrownBy(() -> validator.validate(token))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid reset token");
    }

    @Test
    void blankToken_throwsIllegalArgumentException() {
        String token = "   ";

        assertThatThrownBy(() -> validator.validate(token))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid reset token");
    }
}
