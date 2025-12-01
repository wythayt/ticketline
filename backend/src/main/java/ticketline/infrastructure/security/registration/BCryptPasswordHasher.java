package ticketline.infrastructure.security.registration;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ticketline.infrastructure.exception.unchecked.InvalidPasswordException;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(CharSequence raw) {
        if (raw == null || raw.isEmpty()) {
            throw new InvalidPasswordException("Password must not be empty or blank");
        }
        return encoder.encode(raw);
    }

    @Override
    public boolean matches(CharSequence raw, String hash) {
        if (raw == null || raw.isEmpty()) {
            throw new InvalidPasswordException("Password must not be empty or blank");
        }
        if (hash == null || hash.isBlank()) {
            throw new InvalidPasswordException("Stored password hash is invalid");
        }
        return encoder.matches(raw, hash);
    }
}
