package ticketline.application.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.application.security.LoginAttemptService;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.JwtTokenizer;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Primary
@Service
public class UserLoginServiceImpl implements UserLoginService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtTokenizer jwtTokenizer;
    private final LoginAttemptService attempts;

    public UserLoginServiceImpl(UserRepository userRepository,
                                PasswordHasher passwordHasher,
                                JwtTokenizer jwtTokenizer,
                                LoginAttemptService attempts) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtTokenizer = jwtTokenizer;
        this.attempts = attempts;
    }

    @Override
    public LoginResult login(LoginRequestDto dto) {
        throw new UnsupportedOperationException("login service not implemented");
    }
}