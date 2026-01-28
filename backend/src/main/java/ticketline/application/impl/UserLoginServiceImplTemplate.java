package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.application.auth.login.LoginCommand;
import ticketline.application.auth.login.LoginResult;
import ticketline.application.auth.login.UserLoginService;
import ticketline.domain.repository.UserRepositoryTemplate;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserLoginServiceImplTemplate implements UserLoginService {

    private final UserRepositoryTemplate userRepository;
    private final PasswordHasher passwordHasher;

    public UserLoginServiceImplTemplate(UserRepositoryTemplate userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    //@Override
    //public LoginResult login(LoginRequestDto dto) {
    //    throw new UnsupportedOperationException("Not implemented");
    //}

    @Override
    public LoginResult login(LoginCommand dto) {
        return null;
    }
}
