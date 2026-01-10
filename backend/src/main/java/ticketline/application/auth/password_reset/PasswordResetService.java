package ticketline.application.auth.password_reset;

public interface PasswordResetService {

    void requestReset(String email, ResetInitiator initiator);

    void resetPassword(String token, String newPassword);
}
