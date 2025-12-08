package ticketline.api.mapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import ticketline.application.auth.login.LoginResult;

import java.util.List;

@Component
public class LoginHttpMapper {

    public ResponseEntity<?> toResponse(LoginResult r) {
        if (r.isSuccess()) {
            return ResponseEntity.ok(new LoginSuccessPayload(r.getToken(), r.getEmail(), r.getRoles()));
        }
        if (r.isLocked()) {
            return ResponseEntity.status(HttpStatus.LOCKED)
                .body(new ErrorPayload("locked", r.getReason()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorPayload("unauthorized", "Invalid credentials"));
    }

    public record LoginSuccessPayload(String token, String email, List<String> roles) {
    }

    public record ErrorPayload(String code, String message) {
    }
}
