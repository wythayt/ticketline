package ticketline.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ticketline.application.logout.LogoutService;

@RestController
@RequestMapping("/api")
public class LogoutEndpoint {

    private final LogoutService logoutService;

    public LogoutEndpoint(LogoutService logoutService) {
        this.logoutService = logoutService;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String key = authorizationHeader != null ? authorizationHeader : "";
        logoutService.logout(key);

        return ResponseEntity.noContent().build(); // 204
    }
}