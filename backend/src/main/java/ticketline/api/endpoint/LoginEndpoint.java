package ticketline.api.endpoint;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.auth.login.LoginResult;
import ticketline.application.auth.login.UserLoginService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LoginEndpoint {

    private final UserLoginService service;

    public LoginEndpoint(UserLoginService service) {
        this.service = service;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) {
        LoginResult result = service.login(dto);

        if (result.isSuccess()) {
            return ResponseEntity.ok(
                new LoginSuccessPayload(result.getToken(), result.getEmail(), result.getRoles())
            );
        }

        if (result.isLocked()) {
            return ResponseEntity.status(HttpStatus.LOCKED)
                .body(new ErrorPayload("locked", result.getReason()));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorPayload("unauthorized", "Invalid credentials"));
    }

    public static final class LoginSuccessPayload {
        private final String token;
        private final String email;
        private final List<String> roles;

        public LoginSuccessPayload(String token, String email, List<String> roles) {
            this.token = token;
            this.email = email;
            this.roles = roles;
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
    }

    public static final class ErrorPayload {
        private final String code;
        private final String message;

        public ErrorPayload(String code, String message) {
            this.code = code;
            this.message = message;
        }

        public String getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }
    }
}
