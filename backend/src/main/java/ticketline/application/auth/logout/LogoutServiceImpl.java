package ticketline.application.auth.logout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.repository.UserRepository;

@Service
public class LogoutServiceImpl implements LogoutService {

    private final UserRepository users;

    public LogoutServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional
    public void logout(String username) {
        if (username == null || username.isBlank()) return;

        users.findByEmailIgnoreCase(username).ifPresent(u -> {
            Integer ver = (u.getTokenVersion() == 0) ? 0 : u.getTokenVersion();
            u.setTokenVersion(ver + 1);
            users.save(u);
        });
        // If user not found, do nothing (idempotent) -> still return 204
    }
}
