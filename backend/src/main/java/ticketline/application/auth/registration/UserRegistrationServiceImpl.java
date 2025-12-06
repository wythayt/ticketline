package ticketline.application.auth.registration;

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
