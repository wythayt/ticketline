package ticketline.api.endpoint;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.user_account.ProfileResponseDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.user_account.UserAccountService;
import ticketline.domain.model.User;

@RestController
@RequestMapping("/api/account")
public class AccountEndpoint {

    private final UserAccountService userAccountService;
    private final UserMapper userMapper;

    public AccountEndpoint(UserAccountService userAccountService, UserMapper userMapper) {
        this.userAccountService = userAccountService;
        this.userMapper = userMapper;
    }

    @GetMapping("/profile")
    public ProfileResponseDto getProfile() {
        User user = userAccountService.getProfile();
        return userMapper.toProfileResponse(user);
    }

    @PutMapping("/profile")
    public ProfileResponseDto updateProfile(@RequestBody @Valid ProfileUpdateRequestDto dto) {
        User updated = userAccountService.updateProfile(dto);
        return userMapper.toProfileResponse(updated);
    }
}
