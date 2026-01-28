package ticketline.api.mapper;

import org.mapstruct.Mapper;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.api.dto.user_account.ProfileResponseDto;
import ticketline.domain.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(RegistrationRequestDto dto, String passwordHash);

    RegistrationResponseDto toResponse(User user);

    ProfileResponseDto toProfileResponse(User user);

    User toEntityFromAdminCreate(CreateUserRequestDto dto, String passwordHash);
}
