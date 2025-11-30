package ticketline.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.application.UserRegistrationService;

@RestController
@RequestMapping("/api")
public class RegistrationEndpoint {

    @Autowired
    private UserRegistrationService service;

    @PostMapping(value = "/register")
    public ResponseEntity<RegistrationResponseDto> register(
        @RequestPart("data") RegistrationRequestDto dto
    ) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
