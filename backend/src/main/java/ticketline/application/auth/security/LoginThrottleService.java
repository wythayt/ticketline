package ticketline.application.auth.security;

import ticketline.application.auth.login.LoginClient;

public interface LoginThrottleService {
    boolean isBlocked(LoginClient client);

    boolean onFailure(LoginClient client, String maskedEmail);

    void onSuccess(LoginClient client);
}
