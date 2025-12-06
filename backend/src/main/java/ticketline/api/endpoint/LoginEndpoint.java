package ticketline.api.endpoint;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.auth.login.LoginCommand;
import ticketline.api.mapper.LoginHttpMapper;
import ticketline.application.auth.login.UserLoginService;
import ticketline.application.auth.validation.AuthFieldValidator;

import java.util.Arrays;

@RestController
@RequestMapping("/api")
public class LoginEndpoint {

    private final UserLoginService service;
    private final AuthFieldValidator validator;
    private final LoginHttpMapper mapper;

    public LoginEndpoint(UserLoginService service, AuthFieldValidator validator, LoginHttpMapper mapper) {
        this.service = service;
        this.validator = validator;
        this.mapper = mapper;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) {
        // 1) validate input (will throw ValidationException on problems)
        validator.validateLogin(dto);

        // 2) map DTO -> command
        char[] pwd = dto.getPassword().toString().toCharArray();
        LoginCommand cmd = new LoginCommand(dto.getEmail(), pwd);

        try {
            // 3) call application service
            var result = service.login(cmd);

            // 4) map result -> HTTP response
            return mapper.toResponse(result);
        } finally {
            // 5) scrub password from memory
            Arrays.fill(pwd, '\0');
        }
    }
}
