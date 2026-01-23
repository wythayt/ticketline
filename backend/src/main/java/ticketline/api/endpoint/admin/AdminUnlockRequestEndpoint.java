package ticketline.api.endpoint.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockRequestStatus;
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
    public ResponseEntity<List<UnlockRequestDto>> list(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "10") int size,
        @RequestParam(name = "status", required = false) String status,
        @RequestParam(name = "resolvedBy", required = false) String resolvedBy,
        @RequestParam(name = "sort", defaultValue = "NEWEST") String sort
    ) {
        UnlockRequestStatus statusValue = null;
        if (status != null && !status.isBlank()) {
            statusValue = UnlockRequestStatus.valueOf(status.trim().toUpperCase());
        }
        Sort.Direction direction = "OLDEST".equalsIgnoreCase(sort)
            ? Sort.Direction.ASC
            : Sort.Direction.DESC;

        Page<UnlockRequestDto> pageResult = unlockRequestService.list(
            page,
            size,
            statusValue,
            resolvedBy,
            direction
        );

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", String.valueOf(pageResult.getTotalElements()));
        headers.add("X-Has-More", String.valueOf(pageResult.hasNext()));
        return ResponseEntity.ok().headers(headers).body(pageResult.getContent());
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
