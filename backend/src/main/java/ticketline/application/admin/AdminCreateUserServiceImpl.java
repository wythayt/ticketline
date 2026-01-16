package ticketline.application.admin;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.application.auth.validation.AuthFieldValidator;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;
import ticketline.infrastructure.security.registration.PasswordHasher;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AdminCreateUserServiceImpl implements  AdminCreateUserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordResetService passwordResetService;
    private final AuthFieldValidator validator;
    private final PasswordHasher passwordHasher;
    private static final SecureRandom RNG = new SecureRandom();

    public AdminCreateUserServiceImpl(
        UserRepository userRepository,
        UserMapper userMapper,
        PasswordResetService passwordResetService,
        AuthFieldValidator validator,
        PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordResetService = passwordResetService;
        this.validator = validator;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public CreateUserResponseDto create(CreateUserRequestDto req) {
        if (userRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new EmailAlreadyExistsException(req.getEmail());
        }
        validator.validateUserFromAdmin(req);

        String randomPassword = generatePassword();
        User user = userMapper.toEntityFromAdminCreate(req, randomPassword);
        user.setActivationPending(true);
        userRepository.save(user);

        passwordResetService.requestReset(user.getEmail(), ResetInitiator.ADMIN);

        return new CreateUserResponseDto(user.getId(), "User created. Reset email sent.");
    }

    private String generatePassword() {
        byte[] bytes = new byte[32];
        RNG.nextBytes(bytes);
        String pass = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return passwordHasher.hash(pass);
    }
}
