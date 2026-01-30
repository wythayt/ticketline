package ticketline.application.admin;

import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;

/**
 * Service for creating new users in the admin context.
 */
public interface AdminCreateUserService {

    /**
     * Creates a new user based on the provided request DTO.
     *
     * @param req the user creation request DTO
     * @return the response DTO containing details of the created user
     */
    CreateUserResponseDto create(CreateUserRequestDto req);
}
