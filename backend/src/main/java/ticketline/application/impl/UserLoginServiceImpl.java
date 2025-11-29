package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserLoginServiceImpl implements UserLoginService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserLoginServiceImpl(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public LoginResult login(LoginRequestDto dto) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
