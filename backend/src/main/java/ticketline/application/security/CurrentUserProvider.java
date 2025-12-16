package ticketline.application.security;

/**
 * Provides the currently authenticated user.
 */
public interface CurrentUserProvider {

    /**
     * Retrieves the currently authenticated user.
     *
     * @return the AuthenticatedUser
     */
    AuthenticatedUser get();
}
