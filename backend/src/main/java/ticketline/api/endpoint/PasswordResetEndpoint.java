package ticketline.api.endpoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.auth.ForgotPasswordRequestDto;
import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordRequestDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;
import ticketline.api.dto.auth.ResetTokenRemainingResponseDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;

/**
 * REST controller for handling user-initiated password reset flows.
 * <p>
 * Exposes two operations:
 * <ul>
 *     <li>Requesting a password reset email</li>
 *     <li>Submitting a new password using the reset token</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
public class PasswordResetEndpoint {

    private final PasswordResetService passwordResetService;

    public PasswordResetEndpoint(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    /**
     * Initiates the password reset process for a user.
     *
     * @param request user's email
     * @return an acknowledgment message
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponseDto> forgotPassword(
        @RequestBody ForgotPasswordRequestDto request
    ) {
        passwordResetService.requestReset(request.getEmail(), ResetInitiator.USER);
        ForgotPasswordResponseDto response =
            new ForgotPasswordResponseDto("If an account exists for this email, a reset link was sent.");
        return ResponseEntity.ok(response);
    }

    /**
     * Completes the password reset by validating the token and applying
     * the new password.
     *
     * @param request reset token and new password pair
     * @return a success message
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ResetPasswordResponseDto> resetPassword(
        @RequestBody ResetPasswordRequestDto request
    ) {
        passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
        ResetPasswordResponseDto response =
            new ResetPasswordResponseDto("Password has been reset.");
        return ResponseEntity.ok(response);
    }

    /**
     * Returns remaining validity time (in seconds) for a given reset token.
     * Returns 0 if the token is expired. For invalid tokens, the service
     * should throw the same exceptions as the reset endpoint (mapped to 400/409).
     */
    @GetMapping("/reset-password/remaining")
    public ResponseEntity<ResetTokenRemainingResponseDto> getRemaining(
        @RequestParam("token") String token
    ) {
        long remaining = passwordResetService.getRemainingSeconds(token);
        return ResponseEntity.ok(new ResetTokenRemainingResponseDto(remaining));
    }
}
