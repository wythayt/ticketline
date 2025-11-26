package ticketline.infrastructure.security.registration;

import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    @Override
    public String hash(String raw) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public boolean matches(String raw, String hash) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
