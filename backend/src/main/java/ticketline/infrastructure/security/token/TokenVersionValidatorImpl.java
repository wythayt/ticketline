package ticketline.infrastructure.security.token;

import org.springframework.stereotype.Component;
import ticketline.domain.repository.UserRepository;

@Component
public class TokenVersionValidatorImpl implements TokenVersionValidator {

    private final UserRepository userRepository;

    public TokenVersionValidatorImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isValid(String username, int tokenVersionFromToken) {
        throw new UnsupportedOperationException("isValid not implemented");
    }
}
