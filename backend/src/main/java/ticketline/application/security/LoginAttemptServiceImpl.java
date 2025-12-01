package ticketline.application.security;

import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

public class LoginAttemptServiceImpl implements LoginAttemptService {
    private final UserRepository userRepository;

    public LoginAttemptServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onSuccess(User user) {
        throw new UnsupportedOperationException("onSuccess not implemented");
    }

    @Override
    public void onFailure(User user) {
        throw new UnsupportedOperationException("onFailure not implemented");
    }

    @Override
    public boolean isLocked(User user) {
        throw new UnsupportedOperationException("isLocked not implemented");
    }
}
