package ticketline.api.endpoint.admin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.application.unlock.UnlockRequestService;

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
}
