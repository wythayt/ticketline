package ticketline.application.auth.registration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.domain.model.User;

import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
public class UserRegistrationServiceImpl implements UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;
    private final AuthFieldValidatorImpl validator;
    private final Logger LOGGER = LoggerFactory.getLogger(UserRegistrationServiceImpl.class);

    protected UserRegistrationServiceImpl(
        UserRepository userRepository,
        PasswordHasher passwordHasher,
        UserMapper userMapper,
        AuthFieldValidatorImpl validator
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
        this.validator = validator;
    }

    @Override
    public RegistrationResult register(RegistrationRequestDto dto) {

        LOGGER.trace("Register called email={} r={}", dto != null ? dto.getEmail() : null, MDC.get("r"));

        validator.validate(dto);

        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            LOGGER.warn("Registration rejected: email already exists email={} r={}",
                dto.getEmail(), MDC.get("r"));

            RegistrationResult result = new RegistrationResult();
            result.setCreated(false);
            result.setUser(null);
            return result;
        }

        LOGGER.debug("Creating new user email={} r={}", dto.getEmail(), MDC.get("r"));

        String hashedPassword = passwordHasher.hash(dto.getPassword());
        User user = userMapper.toEntity(dto, hashedPassword);

        userRepository.save(user);

        LOGGER.info("User registered successfully userId={} email={} r={}",
            user.getId(), user.getEmail(), MDC.get("r"));

        RegistrationResult result = new RegistrationResult();
        result.setCreated(true);
        result.setUser(user);

        return result;
    }
}
