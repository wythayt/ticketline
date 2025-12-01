package ticketline.application;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import ticketline.api.dto.login.LoginRequestDto;

@Primary
public interface UserLoginService {
    LoginResult login(LoginRequestDto dto);
}
