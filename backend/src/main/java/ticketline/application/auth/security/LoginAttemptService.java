package ticketline.application.auth.security;

import org.springframework.stereotype.Service;
import ticketline.domain.model.User;

public interface LoginAttemptService {
    void onSuccess(User user);

    void onFailure(User user);

    boolean isLocked(User user);
}
