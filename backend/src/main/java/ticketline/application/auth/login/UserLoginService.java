package ticketline.application.auth.login;

import ticketline.api.dto.login.LoginRequestDto;


public interface UserLoginService {
    LoginResult login(LoginRequestDto dto);
}
