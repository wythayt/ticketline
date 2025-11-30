package ticketline.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.application.UserRegistrationService;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final UserRegistrationService userRegistrationService;

    public RegistrationController(UserRegistrationService userRegistrationService) {
        this.userRegistrationService = userRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequestDto dto) {
        try {
            var result = userRegistrationService.register(dto);
            return ResponseEntity.ok(result);
        } catch (EmailAlreadyExistsException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("EMAIL_EXISTS", "Email already exists: " + dto.getEmail()));
        }
    }

    public record ErrorResponse(String code, String message) {}
}
