package ticketline.application.impl;

import org.springframework.stereotype.Component;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.application.RegistrationValidator;

@Component
public class RegistrationValidatorImpl implements RegistrationValidator {

    @Override
    public void validateName(String firstName, String lastName) {
    }

    @Override
    public void validateEmail(String email) {

    }

    @Override
    public void validatePassword(String password) {

    }

    @Override
    public void validate(RegistrationRequestDto dto) {

    }
}
