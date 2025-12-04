package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.RegistrationResult;
import ticketline.application.UserRegistrationService;
import ticketline.domain.model.User;

import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserRegistrationServiceImpl implements UserRegistrationService {

    protected final UserRepository userRepository;
    protected final PasswordHasher passwordHasher;
    protected final UserMapper userMapper;
    protected final RegistrationValidatorImpl validator;

    protected UserRegistrationServiceImpl(
        UserRepository userRepository,
        PasswordHasher passwordHasher,
        UserMapper userMapper,
        RegistrationValidatorImpl validator
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
        this.validator = validator;
    }

    @Override
    public RegistrationResult register(RegistrationRequestDto dto) {

        validator.validate(dto);

        RegistrationResult result = new RegistrationResult();

        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            result.setCreated(false);
            result.setUser(null);
            return result;
        }

        String hashedPassword = passwordHasher.hash(dto.getPassword());

        User user = userMapper.toEntity(dto, hashedPassword);

        userRepository.save(user);

        result.setCreated(true);
        result.setUser(user);

        return result;
    }
}
