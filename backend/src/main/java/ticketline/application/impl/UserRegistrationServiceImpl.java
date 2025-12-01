package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.RegistrationResult;
import ticketline.application.UserRegistrationService;
import ticketline.domain.repository.UserRepositoryTemplate;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserRegistrationServiceImpl implements UserRegistrationService {

    protected final UserRepositoryTemplate userRepository;
    protected final PasswordHasher passwordHasher;
    protected final UserMapper userMapper;

    protected UserRegistrationServiceImpl(
        UserRepositoryTemplate userRepository,
        PasswordHasher passwordHasher,
        UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
    }

    @Override
    public RegistrationResult register(RegistrationRequestDto dto) {
        throw new RuntimeException("Not implemented");
    }
}
