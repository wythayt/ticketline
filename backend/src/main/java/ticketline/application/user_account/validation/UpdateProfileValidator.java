package ticketline.application.user_account.validation;

import org.springframework.stereotype.Component;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.domain.model.User;
import ticketline.infrastructure.exception.unchecked.ProfileEmailAlreadyUsedException;

import java.util.Optional;

@Component
public class UpdateProfileValidator {

    public void validate(ProfileUpdateRequestDto req, User currentUser, Optional<User> existing) {
        if (existing.isPresent() &&
            !existing.get().getId().equals(currentUser.getId())) {

            throw new ProfileEmailAlreadyUsedException(
                "email",
                "Email already exists: " + req.getEmail()
            );
        }

        AuthFieldValidatorImpl authFieldValidator = new AuthFieldValidatorImpl();
        authFieldValidator.validateName(req.getFirstName(), req.getLastName());
        authFieldValidator.validateEmail(req.getEmail());
    }
}
