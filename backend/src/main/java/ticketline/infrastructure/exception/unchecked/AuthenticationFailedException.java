package ticketline.infrastructure.exception.unchecked;

public class AuthenticationFailedException extends RuntimeException {
    public AuthenticationFailedException(String email) {
        super("Authentication failed for email: " + email);
    }
}

