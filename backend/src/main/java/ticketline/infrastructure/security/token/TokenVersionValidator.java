package ticketline.infrastructure.security.token;

public interface TokenVersionValidator {
    boolean isValid(String username, int tokenVersionFromToken);
}
