package ticketline.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.api.dto.login.LoginResponseDto;
import ticketline.application.UserLoginService;

@RestController
@RequestMapping("/api")
public class LoginEndpoint {

    private final UserLoginService service;

    public LoginEndpoint(UserLoginService service) {
        this.service = service;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto dto) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
