package ticketline.api.endpoint;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockResponseDto;
import ticketline.application.unlock.UnlockRequestService;


/**
 * REST endpoint for creating account unlock requests.
 */
@RestController
@RequestMapping("/api/unlock-requests")
public class UnlockRequestEndpoint {

    private final UnlockRequestService unlockRequestService;

    public UnlockRequestEndpoint(UnlockRequestService unlockRequestService) {
        this.unlockRequestService = unlockRequestService;
    }

    /**
     * Creates a new unlock request.
     *
     * @param dto unlock request payload
     * @return unlock request response
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UnlockResponseDto> create(@RequestBody UnlockRequestCreateDto dto) {
        UnlockResponseDto response = unlockRequestService.create(dto);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

}
