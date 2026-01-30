package ticketline.application.auth.logout;

/**
 * Service for handling user logout operations.
 */
public interface LogoutService {

    /**
     * Logs out the user with the specified username.
     *
     * @param username the username of the user to log out
     */
    void logout(String username);
}
