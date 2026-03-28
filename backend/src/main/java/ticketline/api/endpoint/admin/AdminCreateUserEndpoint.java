package ticketline.api.endpoint.admin;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.application.admin.AdminCreateUserService;

@RestController
@RequestMapping("/api/admin/create-user")
public class AdminCreateUserEndpoint {

    private final AdminCreateUserService service;

    public AdminCreateUserEndpoint(AdminCreateUserService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CreateUserResponseDto> create(@RequestBody CreateUserRequestDto req) {
        CreateUserResponseDto res = service.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
}
