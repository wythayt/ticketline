package ticketline.application.auth.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.time.OffsetDateTime;

@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {
    private static final Logger LOG = LoggerFactory.getLogger(LoginAttemptServiceImpl.class);
    private final UserRepository userRepository;
    private final EmailService emailService;

    public LoginAttemptServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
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
            try {
                emailService.sendLoginLockNotificationMail(user);
            } catch (RuntimeException ex) {
                LOG.warn("Failed to send login lock notification email for userId={}", user.getId(), ex);
            }
        }

        userRepository.save(user);
    }

    @Override
    public boolean isLocked(User user) {
        return user != null && user.isLocked();
    }
}
