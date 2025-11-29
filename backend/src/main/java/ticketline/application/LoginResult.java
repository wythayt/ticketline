package ticketline.application;

import ticketline.api.dto.login.LoginResponseDto;
import ticketline.domain.model.User;

public class LoginResult {

    private final User user;

    public LoginResult(User user) {
        this.user = user;
    }

    public LoginResponseDto toResponseDto() {
        return new LoginResponseDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail()
        );
    }

    public User getUser() {
        return user;
    }
}
