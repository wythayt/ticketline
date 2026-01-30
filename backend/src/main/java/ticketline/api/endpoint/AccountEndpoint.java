package ticketline.api.endpoint;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.user_account.AccountOverviewDto;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileResponseDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.user_account.PaymentMethodService;
import ticketline.application.user_account.UserAccountService;
import ticketline.domain.model.User;
import ticketline.infrastructure.security.JwtTokenizer;

import java.util.Collections;

/**
 * REST endpoint for account profile and lifecycle management.
 */
@RestController
@RequestMapping("/api/account")
public class AccountEndpoint {
    private final UserAccountService userAccountService;
    private final PaymentMethodService paymentMethodService;
    private final UserMapper userMapper;
    private final JwtTokenizer jwtTokenizer;

    public AccountEndpoint(UserAccountService userAccountService, PaymentMethodService paymentMethodService, UserMapper userMapper, JwtTokenizer jwtTokenizer) {
        this.userAccountService = userAccountService;
        this.paymentMethodService = paymentMethodService;
        this.userMapper = userMapper;
        this.jwtTokenizer = jwtTokenizer;
    }

    /**
     * Returns account overview for the current user.
     *
     * @return account overview DTO
     */
    @GetMapping("")
    public AccountOverviewDto getAccountOverview() {
        User user = userAccountService.getCurrentUser();
        var profile = userMapper.toProfileResponse(user);
        var paymentMethods = paymentMethodService.list(user.getId());
        return new AccountOverviewDto(profile, paymentMethods);
    }

    /**
     * Updates the profile information and returns a refreshed JWT.
     *
     * @param dto profile update payload
     * @return profile response with updated data and new JWT header
     */
    @PutMapping("/edit")
    public ResponseEntity<ProfileResponseDto> updateProfile(@Valid @RequestBody ProfileUpdateRequestDto dto) {
        User updated = userAccountService.updateProfile(dto);

        String jwt = jwtTokenizer.getAuthToken(
            updated.getEmail(),
            Collections.singletonList(updated.getRole())
        );

        return ResponseEntity
            .ok()
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
            .body(userMapper.toProfileResponse(updated));
    }

    /**
     * Changes the current user's password.
     *
     * @param dto password change payload
     */
    @PostMapping("/edit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody PasswordChangeRequestDto dto) {
        userAccountService.changePassword(dto);
    }

    /**
     * Deletes the current user's account.
     */
    @DeleteMapping("")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount() {
        userAccountService.deleteAccount();
    }
}
