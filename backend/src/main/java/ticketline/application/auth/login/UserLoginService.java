package ticketline.application.auth.login;

/**
 * Service responsible for handling user authentication.
 * <p>
 * This service performs the application-level login flow:
 * validating the login command, retrieving the user, checking
 * account status (such as lock state), verifying the password,
 * managing login-attempt tracking, and producing a {@link LoginResult}
 * describing the outcome.
 */
public interface UserLoginService {

    /**
     * Attempts to authenticate a user based on the provided login command.
     *
     * @param dto the login command containing the credentials; must not be {@code null}
     * @return a {@link LoginResult} describing whether authentication succeeded,
     * whether the account is locked, and containing the associated session
     * data (such as a newly minted JWT) if successful
     */
    LoginResult login(LoginCommand dto);
}
