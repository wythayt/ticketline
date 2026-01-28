package ticketline.application.auth.validation;

import org.springframework.stereotype.Component;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.infrastructure.exception.unchecked.ValidationException;

@Component
public class AuthFieldValidatorImpl implements AuthFieldValidator {

    @Override
    public void validateName(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank()) {
            throw new ValidationException("First name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new ValidationException("Last name is required");
        }
        if (!firstName.matches("^[A-Za-zÄÖÜäöüß\\- ]{2,50}$")) {
            throw new ValidationException("Invalid first name format");
        }
        if (!lastName.matches("^[A-Za-zÄÖÜäöüß\\- ]{2,50}$")) {
            throw new ValidationException("Invalid last name format");
        }
    }

    @Override
    public void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ValidationException("Invalid email format");
        }
    }

    @Override
    public void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password is required");
        }
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new ValidationException("Password must contain an uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new ValidationException("Password must contain a lowercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            throw new ValidationException("Password must contain a digit");
        }
        if (!password.matches(".*[!@#$%^&*].*")) {
            throw new ValidationException("Password must contain a special character");
        }

    }

    @Override
    public void validate(RegistrationRequestDto dto) {
        validateName(dto.getFirstName(), dto.getLastName());
        validateEmail(dto.getEmail());
        validatePassword(dto.getPassword());
    }

    @Override
    public void validateLogin(LoginRequestDto dto) {
        validateEmail(dto.getEmail());
        validatePassword(dto.getPassword().toString());
    }

    @Override
    public void validateUserFromAdmin(CreateUserRequestDto dto) {
        validateName(dto.getFirstName(), dto.getLastName());
        validateEmail(dto.getEmail());
    }
}
