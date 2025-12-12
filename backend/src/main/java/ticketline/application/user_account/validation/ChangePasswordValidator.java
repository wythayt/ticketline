package ticketline.application.user_account.validation;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.infrastructure.exception.unchecked.PasswordMissmatchException;

@Component
public class ChangePasswordValidator {

    public void validate(PasswordChangeRequestDto req, String passwordHash) {
        if (!BCrypt.checkpw(req.getCurrentPassword(), passwordHash)) {
            throw new PasswordMissmatchException("Current password is incorrect");
        }

        AuthFieldValidatorImpl authFieldValidator = new AuthFieldValidatorImpl();
        authFieldValidator.validatePassword(req.getNewPassword());
    }
}
