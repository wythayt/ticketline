package ticketline.application.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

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
    }

    @Override
    public boolean isLocked(User user) {
        return user != null && user.isLocked();
    }
}
