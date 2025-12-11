package ticketline.application.user_account.validation;

import org.springframework.stereotype.Component;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;

@Component
public class ChangePasswordValidator {

    public void validate(PasswordChangeRequestDto req) {

    }

    private boolean isBlank(String s) {
        return false;
    }
}
