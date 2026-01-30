package ticketline.application.auth.validation;

import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.infrastructure.exception.unchecked.ValidationException;

/**
 * Validator interface for validating user registration input.
 *
 * This interface defines all validation methods required to ensure that
 * the data provided during the registration process is complete and
 * follows the expected format.
 *
 * Each method throws an IllegalArgumentException if the validation fails.
 */
public interface AuthFieldValidator {

    /**
     * Validates the user's name.
     *
     * @param firstName the name provided by the user
     * @param lastName the last name provided by the user
     * @throws ValidationException if the name is null, empty, or does not match the required format
     */
    void validateName(String firstName, String lastName);

    /**
     * Validates the user's email address.
     *
     * @param email the email provided by the user
     * @throws ValidationException if the email is null, empty, or does not follow a valid email format
     */
    void validateEmail(String email);

    /**
     * Validates the user's password.
     *
     * @param password the password provided by the user
     * @throws ValidationException if the password is null, too weak, or does not meet security requirements
     */
    void validatePassword(String password);

    /**
     * Performs a full validation of the registration request.
     * This method calls all individual validation methods:
     * name, email, and password.
     *
     * @param dto the complete registration request
     * @throws ValidationException if any field fails validation
     */
    void validate(RegistrationRequestDto dto);

    /**
     * Validates the login request data.
     *
     * @param dto the login request containing email and password
     * @throws ValidationException if email or password is null or empty
     */
    void validateLogin(LoginRequestDto dto);

    /**
     * Validates the admin user creation request data.
     *
     * @param dto the create user request containing user details
     * @throws ValidationException if any field fails validation
     */
    void validateUserFromAdmin(CreateUserRequestDto dto);
}
