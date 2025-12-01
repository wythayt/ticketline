package ticketline.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.RegistrationResult;
import ticketline.application.UserRegistrationService;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;

@RestController
@RequestMapping("/api")
public class RegistrationEndpoint {

    @Autowired
    private UserRegistrationService service;

    @Autowired
    private UserMapper mapper;

    @PostMapping(value = "/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponseDto register(@RequestBody RegistrationRequestDto dto) {

        RegistrationResult result = service.register(dto);

        if (!result.isCreated()) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        RegistrationResponseDto response = mapper.toResponse(result.getUser());
        if (response.getMessage() == null) {
            response.setMessage("User successfully registered");
        }

        return response;
    }
}
