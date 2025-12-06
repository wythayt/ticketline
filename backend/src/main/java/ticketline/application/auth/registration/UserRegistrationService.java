package ticketline.application.auth.registration;

import ticketline.api.dto.registration.RegistrationRequestDto;

/**
 * Service responsible for handling user registration.
 * <p>
 * This service performs all application-level registration steps:
 * validation, duplicate-email checks, password hashing, entity creation,
 * and saving the new user to the database.
 * <p>
 * The result of the operation is returned as a {@link RegistrationResult},
 * which indicates whether a new user account was created and, if successful,
 * contains the created user entity.
 */
public interface UserRegistrationService {

    /**
     * Registers a new user using the provided registration data.
     *
     * @param dto the incoming registration request containing user details;
     *            must not be {@code null}
     * @return a {@link RegistrationResult} describing the outcome of the operation;
     * the result indicates whether the account was created and may contain
     * the persisted user entity on success
     */
    RegistrationResult register(RegistrationRequestDto dto);
}
