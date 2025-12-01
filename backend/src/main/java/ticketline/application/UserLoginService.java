package ticketline.application;

import org.springframework.stereotype.Service;
import ticketline.api.dto.login.LoginRequestDto;

@Service
public interface UserLoginService {
    LoginResult login(LoginRequestDto dto);
}
