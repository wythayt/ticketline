package ticketline.application.security;

import java.util.List;

public class AuthenticatedUser {

    private final String email;
    private final List<String> roles;
    private final Integer tokenVersion;

    public AuthenticatedUser(String email, List<String> roles, Integer tokenVersion) {
        this.email = email;
        this.roles = roles;
        this.tokenVersion = tokenVersion;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getRoles() {
        return roles;
    }

    public Integer getTokenVersion() {
        return tokenVersion;
    }
}