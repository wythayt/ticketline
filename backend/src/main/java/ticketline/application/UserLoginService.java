package ticketline.application;

import ticketline.api.dto.login.LoginRequestDto;

public interface UserLoginService {
    LoginResult login(LoginRequestDto dto);
}
