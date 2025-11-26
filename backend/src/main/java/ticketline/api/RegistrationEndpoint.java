package ticketline.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.application.UserRegistrationService;

@RestController
@RequestMapping("/api")
public class RegistrationEndpoint {

    @Autowired
    private UserRegistrationService service;

    @PostMapping(value = "/register", consumes = {"multipart/form-data"})
    public ResponseEntity<RegistrationResponseDto> register(
        @RequestPart("data") RegistrationRequestDto dto,
        @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
