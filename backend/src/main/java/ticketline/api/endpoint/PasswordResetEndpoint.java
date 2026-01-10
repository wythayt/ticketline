package ticketline.api.endpoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.auth.ForgotPasswordRequestDto;
import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordRequestDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;

@RestController
@RequestMapping("/api")
public class PasswordResetEndpoint {

    private final PasswordResetService passwordResetService;

    public PasswordResetEndpoint(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponseDto> forgotPassword(
        @RequestBody ForgotPasswordRequestDto request
    ) {
        passwordResetService.requestReset(request.getEmail(), ResetInitiator.USER);
        ForgotPasswordResponseDto response =
            new ForgotPasswordResponseDto("If an account exists for this email, a reset link was sent.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ResetPasswordResponseDto> resetPassword(
        @RequestBody ResetPasswordRequestDto request
    ) {
        passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
        ResetPasswordResponseDto response =
            new ResetPasswordResponseDto("Password has been reset.");
        return ResponseEntity.ok(response);
    }
}
