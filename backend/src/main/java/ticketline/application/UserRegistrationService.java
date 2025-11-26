package ticketline.application;

import org.springframework.lang.Nullable;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.registration.RegistrationRequestDto;

public interface UserRegistrationService {
    RegistrationResult register(RegistrationRequestDto dto, @Nullable MultipartFile image);
}
