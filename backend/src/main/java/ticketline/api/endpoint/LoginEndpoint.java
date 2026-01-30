package ticketline.api.endpoint;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.auth.login.LoginClient;
import ticketline.application.auth.login.LoginCommand;
import ticketline.api.mapper.LoginHttpMapper;
import ticketline.application.auth.login.UserLoginService;
import ticketline.application.auth.validation.AuthFieldValidator;

import java.util.Arrays;

/**
 * REST endpoint for authentication login requests.
 */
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

    /**
     * Authenticates a user and returns a login response mapped by {@link LoginHttpMapper}.
     *
     * @param dto login request payload
     * @param request HTTP servlet request used to extract client info
     * @return login response entity
     */
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequestDto dto, HttpServletRequest request) {
        // 1) validate input (will throw ValidationException on problems)
        validator.validateLogin(dto);

        // 2) map DTO -> command
        char[] pwd = dto.getPassword().toString().toCharArray();
        LoginClient client = new LoginClient(extractClientIp(request), extractClientDevice(request));
        LoginCommand cmd = new LoginCommand(dto.getEmail(), pwd, client);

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

    private String extractClientIp(HttpServletRequest request) {
        if (request == null) return "";
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }

    private String extractClientDevice(HttpServletRequest request) {
        if (request == null) return "";
        String deviceId = request.getHeader("X-Device-Id");
        if (deviceId != null && !deviceId.isBlank()) return deviceId.trim();
        String ua = request.getHeader("User-Agent");
        return ua == null ? "" : ua.trim();
    }
}
