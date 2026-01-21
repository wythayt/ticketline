package ticketline.api.endpoint.admin;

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
        if (showAll && (page == null || size == null)) {
            throw new IllegalArgumentException("showAll=true requires page and size");
        }

        int pageValue = page == null ? 0 : Math.max(0, page);
        int sizeValue = size == null ? 50 : size;
        if (sizeValue <= 0) {
            sizeValue = 50;
        }

        List<UserSearchResultDto> all = adminUserService.search(emailLike, role, status, showAll);
        int fromIndex = pageValue * sizeValue;
        if (fromIndex >= all.size()) {
            return ResponseEntity.ok(List.of());
        }
        int toIndex = Math.min(fromIndex + sizeValue, all.size());
        List<UserSearchResultDto> slice = all.subList(fromIndex, toIndex);
        return ResponseEntity.ok(slice);
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<Void> lock(@PathVariable("id") Long id, Principal principal) {
        adminUserService.lockUser(id, principal == null ? null : principal.getName());
        return ResponseEntity.ok().build();
    }

    @Deprecated
    @PostMapping("/{id}/unlock")
    public ResponseEntity<Void> unlock(@PathVariable("id") Long id, Principal principal) {
        adminUserService.unlockUser(id, principal == null ? null : principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/password-reset")
    public ResponseEntity<Void> passwordReset(@PathVariable("id") Long id, Principal principal) {
        adminUserService.requestPasswordReset(id, principal == null ? null : principal.getName());
        return ResponseEntity.ok().build();
    }
}
