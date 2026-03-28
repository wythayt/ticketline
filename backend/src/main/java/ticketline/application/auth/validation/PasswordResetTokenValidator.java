package ticketline.application.auth.validation;

public interface PasswordResetTokenValidator {
    void validate(String token);
}