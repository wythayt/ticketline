package ticketline.application;

import jakarta.annotation.security.PermitAll;
import ticketline.api.dto.login.LoginRequestDto;


public interface UserLoginService {
    LoginResult login(LoginRequestDto dto);
}
