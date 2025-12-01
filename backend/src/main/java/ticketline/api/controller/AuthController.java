package ticketline.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.application.logout.LogoutService;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserLoginService loginService;
    private final LogoutService logoutService;

    public AuthController(UserLoginService loginService, LogoutService logoutService) {
        this.loginService = loginService;
        this.logoutService = logoutService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResult> login(@RequestBody LoginRequestDto dto) {
        throw new UnsupportedOperationException("login endpoint not implemented");
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication auth) {
        throw new UnsupportedOperationException("logout endpoint not implemented");
    }
}
