package ticketline.application.user_account.validation;

import org.springframework.stereotype.Component;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;

@Component
public class UpdateProfileValidator {

    public void validate(ProfileUpdateRequestDto req) {
    }

    private boolean isBlank(String s) {
        return false;
    }
}
