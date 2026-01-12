package ticketline.api.endpoint.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.application.unlock.UnlockRequestService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/unlock-requests")
public class AdminUnlockRequestEndpoint {

    private final UnlockRequestService unlockRequestService;

    public AdminUnlockRequestEndpoint(UnlockRequestService unlockRequestService) {
        this.unlockRequestService = unlockRequestService;
    }

    @GetMapping
    public List<UnlockRequestDto> list() {
        return unlockRequestService.list();
    }

    @GetMapping("/{id}")
    public UnlockRequestDto getById(@PathVariable("id") Long id) {
        return unlockRequestService.getById(id);
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<Void> resolve(@PathVariable("id") Long id, Principal principal) {
        unlockRequestService.resolve(id, principal.getName());
        return ResponseEntity.ok().build();
    }
}
