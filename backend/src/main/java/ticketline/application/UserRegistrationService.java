package ticketline.application;

import ticketline.api.dto.registration.RegistrationRequestDto;

public interface UserRegistrationService {
    RegistrationResult register(RegistrationRequestDto dto);
}
