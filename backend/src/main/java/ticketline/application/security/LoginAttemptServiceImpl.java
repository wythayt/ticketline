package ticketline.application.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.time.OffsetDateTime;

@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {
    private final UserRepository userRepository;

    public LoginAttemptServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void onSuccess(User user) {
        if (user == null) return;
        userRepository.updateFailedAttempts(user.getId(), 0);
    }

    @Override
    @Transactional
    public void onFailure(User user) {
        if (user == null) return;
        int newCount = user.getFailedAttempts() + 1;
        userRepository.updateFailedAttempts(user.getId(), newCount);
        if (newCount >= 5 && !user.isLocked()) {

            user.setLocked(true);
            user.setLockReason("Too many failed login attempts");
            user.setLockTimestamp(OffsetDateTime.now());

            userRepository.save(user);
            userRepository.bumpTokenVersion(user.getId());
        }
    }

    @Override
    public boolean isLocked(User user) {
        return user != null && user.isLocked();
    }
}
