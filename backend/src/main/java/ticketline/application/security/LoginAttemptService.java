package ticketline.application.security;

import org.springframework.stereotype.Service;
import ticketline.domain.model.User;

@Service
public interface LoginAttemptService {
    void onSuccess(User user);

    void onFailure(User user);

    boolean isLocked(User user);
}
