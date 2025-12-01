package ticketline.application.logout;

import org.springframework.stereotype.Service;
import ticketline.domain.repository.UserRepositoryTemplate;

@Service
public class LogoutServiceImpl implements LogoutService {
    private final UserRepositoryTemplate userRepository;

    public LogoutServiceImpl(UserRepositoryTemplate userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void logout(String username) {
        throw new UnsupportedOperationException("logout not implemented");
    }
}
