package ticketline.api.endpoint.admin;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.admin.UserSearchResultDto;
import ticketline.application.admin.AdminUserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserEndpoint {

    private final AdminUserService adminUserService;

    public AdminUserEndpoint(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<List<UserSearchResultDto>> search(
        @RequestParam(name = "emailLike", required = false) String emailLike,
        @RequestParam(name = "role", required = false) String role,
        @RequestParam(name = "status", required = false) String status,
        @RequestParam(name = "showAll", defaultValue = "false") boolean showAll,
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size
    ) {
        // TODO: implement admin search endpoint with pagination rules.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(List.of());
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<Void> lock(@PathVariable("id") Long id, Principal principal) {
        // TODO: implement lock endpoint once service logic is ready.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Deprecated
    @PostMapping("/{id}/unlock")
    public ResponseEntity<Void> unlock(@PathVariable("id") Long id, Principal principal) {
        // TODO: implement unlock endpoint once service logic is ready.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/{id}/password-reset")
    public ResponseEntity<Void> passwordReset(@PathVariable("id") Long id, Principal principal) {
        // TODO: implement password reset endpoint once service logic is ready.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
