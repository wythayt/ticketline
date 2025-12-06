package ticketline.application.auth.security;

import ticketline.domain.model.User;

/**
 * Service responsible for tracking login attempts and determining
 * whether a user account should be considered locked.
 * <p>
 * Implementations typically maintain counters for failed login attempts,
 * reset the counter on successful authentication, and enforce account
 * lock rules (e.g., lock after N failed attempts, apply lock duration, etc.).
 */
public interface LoginAttemptService {

    /**
     * Should be invoked after a successful login attempt.
     * <p>
     * Implementations typically reset any tracked failure counters
     * and may update metadata on the {@link User} object.
     *
     * @param user the authenticated user whose attempt state should be reset;
     *             must not be {@code null}
     */
    void onSuccess(User user);

    /**
     * Should be invoked after a failed login attempt.
     * <p>
     * Implementations typically increment the failure counter,
     * and if configured thresholds are reached, lock the user account.
     *
     * @param user the user who attempted to log in unsuccessfully;
     *             must not be {@code null}
     */
    void onFailure(User user);

    /**
     * Returns whether the given user account is currently locked.
     * <p>
     * The lock may be permanent or temporary depending on policy.
     *
     * @param user the user to check; must not be {@code null}
     * @return {@code true} if the account is locked and should not authenticate;
     * otherwise {@code false}
     */
    boolean isLocked(User user);
}
