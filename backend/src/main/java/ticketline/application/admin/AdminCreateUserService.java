package ticketline.application.admin;

import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;

public interface AdminCreateUserService {

    CreateUserResponseDto create(CreateUserRequestDto req);
}
