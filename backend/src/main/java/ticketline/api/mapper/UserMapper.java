package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.domain.model.User;

@Component
public interface UserMapper {
    User toEntity(RegistrationRequestDto dto, String passwordHash, String profileImagePath);

    RegistrationResponseDto toResponse(User user);
}
