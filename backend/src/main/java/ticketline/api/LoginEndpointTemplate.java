package ticketline.api;
import ticketline.api.dto.UserLoginDto;
import ticketline.application.UserService;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Template endpoint for simple login flows.
 */
@RestController
@RequestMapping(value = "/api/v1/authentication")
public class LoginEndpointTemplate {

    private final UserService userService;

    public LoginEndpointTemplate(UserService userService) {
        this.userService = userService;
    }

    /**
     * Authenticates a user with email and password.
     *
     * @param userLoginDto login request payload
     * @return authentication token or response string
     */
    @PermitAll
    @PostMapping
    public String login(@RequestBody UserLoginDto userLoginDto) {
        return userService.login(userLoginDto);
    }
}
