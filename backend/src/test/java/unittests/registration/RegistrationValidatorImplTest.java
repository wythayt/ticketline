package unittests.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.application.auth.registration.RegistrationValidator;
import ticketline.application.auth.registration.RegistrationValidatorImpl;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

public class RegistrationValidatorImplTest {

    private RegistrationValidator validator;

    @BeforeEach
    void setUp() {
        validator = new RegistrationValidatorImpl();
    }

    // ----------------------------------------------------
    // NAME VALIDATION
    // ----------------------------------------------------

    @Test
    void validateName_shouldThrowWhenFirstNameIsNull() {
        assertThrows(ValidationException.class,
            () -> validator.validateName(null, "Doe"));
    }

    @Test
    void validateName_shouldThrowWhenLastNameIsNull() {
        assertThrows(ValidationException.class,
            () -> validator.validateName("John", null));
    }

    @Test
    void validateName_shouldThrowWhenFirstNameIsBlank() {
        assertThrows(ValidationException.class,
            () -> validator.validateName("   ", "Doe"));
    }

    @Test
    void validateName_shouldThrowWhenLastNameIsBlank() {
        assertThrows(ValidationException.class,
            () -> validator.validateName("John", "   "));
    }

    @Test
    void validateName_shouldThrowForInvalidFirstName() {
        assertThrows(ValidationException.class,
            () -> validator.validateName("1234", "Doe"));
    }

    @Test
    void validateName_shouldThrowForInvalidLastName() {
        assertThrows(ValidationException.class,
            () -> validator.validateName("John", "4567"));
    }

    @Test
    void validateName_shouldPassForValidFirstAndLastName() {
        assertDoesNotThrow(() -> validator.validateName("John", "Doe"));
    }


    // ----------------------------------------------------
    // EMAIL VALIDATION
    // ----------------------------------------------------

    @Test
    void validateEmail_shouldThrowForNull() {
        assertThrows(ValidationException.class,
            () -> validator.validateEmail(null));
    }

    @Test
    void validateEmail_shouldThrowForBlank() {
        assertThrows(ValidationException.class,
            () -> validator.validateEmail(""));
    }

    @Test
    void validateEmail_shouldThrowForInvalidFormat() {
        assertThrows(ValidationException.class,
            () -> validator.validateEmail("invalid_email"));
    }

    @Test
    void validateEmail_shouldPassForValidEmail() {
        assertDoesNotThrow(() -> validator.validateEmail("john@example.com"));
    }


    // ----------------------------------------------------
    // PASSWORD VALIDATION
    // ----------------------------------------------------

    @Test
    void validatePassword_shouldThrowWhenNull() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword(null));
    }

    @Test
    void validatePassword_shouldThrowWhenBlank() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("  "));
    }

    @Test
    void validatePassword_shouldThrowWhenTooShort() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("Ab1!"));
    }

    @Test
    void validatePassword_shouldThrowWhenMissingUppercase() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("password123!"));
    }

    @Test
    void validatePassword_shouldThrowWhenMissingLowercase() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("PASSWORD123!"));
    }

    @Test
    void validatePassword_shouldThrowWhenMissingDigit() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("Password!"));
    }

    @Test
    void validatePassword_shouldThrowWhenMissingSpecialChar() {
        assertThrows(ValidationException.class,
            () -> validator.validatePassword("Password123"));
    }

    @Test
    void validatePassword_shouldPassForStrongPassword() {
        assertDoesNotThrow(() ->
            validator.validatePassword("Password123!")
        );
    }

    // ----------------------------------------------------
    // FULL DTO VALIDATION
    // ----------------------------------------------------

    @Test
    void validateDto_shouldThrowWhenAnyFieldInvalid() {

        RegistrationRequestDto dto = new RegistrationRequestDto();
        dto.setFirstName("");              // invalid
        dto.setLastName("Doe");
        dto.setEmail("wrong-email");       // invalid
        dto.setPassword("weak");           // invalid

        assertThrows(ValidationException.class,
            () -> validator.validate(dto));
    }

    @Test
    void validateDto_shouldPassWhenAllFieldsValid() {

        RegistrationRequestDto dto = new RegistrationRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPassword("Password123!");

        assertDoesNotThrow(() ->
            validator.validate(dto)
        );
    }
}
