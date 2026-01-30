package ticketline.api.endpoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.application.auth.logout.LogoutService;

/**
 * REST endpoint for logout requests.
 */
@RestController
@RequestMapping("/api")
public class LogoutEndpoint {

    private final LogoutService logoutService;

    public LogoutEndpoint(LogoutService logoutService) {
        this.logoutService = logoutService;
    }

    /**
     * Invalidates a login session by revoking the provided token.
     *
     * @param authorizationHeader authorization header containing the token
     * @return 204 No Content
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String key = authorizationHeader != null ? authorizationHeader : "";
        logoutService.logout(key);

        return ResponseEntity.noContent().build(); // 204
    }
}
