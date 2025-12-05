package ticketline.application.auth.registration;

import ticketline.api.dto.registration.RegistrationRequestDto;

public interface UserRegistrationService {
    RegistrationResult register(RegistrationRequestDto dto);
}
