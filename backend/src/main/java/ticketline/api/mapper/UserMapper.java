package ticketline.api.mapper;

import org.mapstruct.Mapper;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.domain.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(RegistrationRequestDto dto, String passwordHash, String profileImagePath);

    RegistrationResponseDto toResponse(User user);
}
