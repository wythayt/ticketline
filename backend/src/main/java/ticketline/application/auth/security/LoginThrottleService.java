package ticketline.application.auth.security;

import ticketline.application.auth.login.LoginClient;

/**
 * Service for throttling login attempts to enhance security.
 */
public interface LoginThrottleService {

    /**
     * Checks if the given client is currently blocked from making login attempts.
     *
     * @param client the login client to check
     * @return true if the client is blocked, false otherwise
     */
    boolean isBlocked(LoginClient client);

    /**
     * Should be invoked after a failed login attempt.
     * <p>
     * Implementations typically increment the failure counter,
     * and if configured thresholds are reached, block the client.
     *
     * @param client      the login client that attempted to log in unsuccessfully;
     *                    must not be {@code null}
     * @param maskedEmail the masked email associated with the login attempt
     * @return true if the client is now blocked, false otherwise
     */
    boolean onFailure(LoginClient client, String maskedEmail);

    /**
     * Should be invoked after a successful login attempt.
     * <p>
     * Implementations typically reset any tracked failure counters
     * for the client.
     *
     * @param client the authenticated login client whose attempt state should be reset;
     *               must not be {@code null}
     */
    void onSuccess(LoginClient client);
}
