package ticketline.application.auth.login;

import ticketline.api.dto.login.LoginResponseDto;
import ticketline.domain.model.User;

import java.util.List;

public class LoginResult {

    private final boolean success;
    private final String token;
    private final String email; // email is the username in JWT
    private final List<String> roles;
    private final String reason;
    private final boolean locked;
    private final User user; // only on success

    public LoginResult(
        boolean success,
        String token,
        String email,
        List<String> roles,
        String reason,
        boolean locked,
        User user
    ) {
        this.success = success;
        this.token = token;
        this.email = email;
        this.roles = roles;
        this.reason = reason;
        this.locked = locked;
        this.user = user;
    }

    public static LoginResult success(String token, User user) {
        return new LoginResult(
            true,
            token,
            user.getEmail(), // subject for JWT
            List.of(user.getRole()), // role from entity
            null,
            false,
            user
        );
    }

    public static LoginResult failure(String reason) {
        return new LoginResult(
            false,
            null,
            null,
            List.of(),
            reason,
            false,
            null
        );
    }

    public static LoginResult locked(String reason) {
        return new LoginResult(
            false,
            null,
            null,
            List.of(),
            reason,
            true,
            null
        );
    }

    public LoginResponseDto toResponseDto() {
        if (user == null) return null;

        return new LoginResponseDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail()
        );
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getRoles() {
        return roles;
    }

    public String getReason() {
        return reason;
    }

    public User getUser() {
        return user;
    }
}
