package ticketline.application.auth.security;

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
        boolean changed = false;

        if (user.getFailedAttempts() != 0) {
            user.setFailedAttempts(0);
            changed = true;
        }
        if (user.isLocked()) {
            user.setLocked(false);
            user.setLockReason(null);
            user.setLockTimestamp(null);
            changed = true;
        }
        if (changed) {
            userRepository.save(user);
        }
    }

    @Override
    @Transactional
    public void onFailure(User user) {
        if (user == null || user.isActivationPending() || user.isDeleted()) return;

        int newCount = user.getFailedAttempts() + 1;
        user.setFailedAttempts(newCount);

        if (newCount >= 5 && !user.isLocked()) {
            user.setLocked(true);
            user.setLockReason("Too many failed login attempts");
            user.setLockTimestamp(OffsetDateTime.now());
            if (user.getId() != null) {
                userRepository.bumpTokenVersion(String.valueOf(user.getId()));
            }
        }

        userRepository.save(user);
    }

    @Override
    public boolean isLocked(User user) {
        return user != null && user.isLocked();
    }
}
