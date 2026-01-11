package ticketline.application.auth.password_reset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;
import ticketline.infrastructure.security.registration.SecureTokenGenerator;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private static final String GENERIC_MESSAGE =
        "If an account exists for this email, a reset link was sent.";

    private static final Duration TOKEN_TTL = Duration.ofMinutes(15);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final SecureTokenGenerator tokenGenerator;
    private final PasswordHasher passwordHasher;
    private final EmailService mailSender;

    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    SecureTokenGenerator tokenGenerator,
                                    PasswordHasher passwordHasher,
                                    EmailService mailSender) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordHasher = passwordHasher;
        this.mailSender = mailSender;
    }

    @Override
    public ForgotPasswordResponseDto requestReset(String email, ResetInitiator initiator) {
        String trimmed = email == null ? "" : email.trim();

        if (trimmed.isEmpty()) {
            log.debug("Password reset requested with empty email (initiator={})", initiator);
            return new ForgotPasswordResponseDto(GENERIC_MESSAGE);
        }

        Optional<User> maybeUser = userRepository.findByEmailIgnoreCase(trimmed);

        if (maybeUser.isEmpty()) {
            log.info("Password reset requested for non-existent email '{}', initiator={}", trimmed, initiator);
            return new ForgotPasswordResponseDto(GENERIC_MESSAGE);
        }

        User user = maybeUser.get();

        if (user.isLocked()) {
            log.info("Password reset requested for LOCKED user id={}, email={}, initiator={}",
                user.getId(), user.getEmail(), initiator);
            // no token, special mail
            mailSender.sendLockedAccountMail(user);
        } else {
            log.info("Password reset requested for existing UNLOCKED user id={}, email={}, initiator={}",
                user.getId(), user.getEmail(), initiator);

            PasswordResetToken token = createTokenForUser(user);
            tokenRepository.save(token);
            mailSender.sendPasswordResetMail(user, token);
        }

        // user always sees the same message
        return new ForgotPasswordResponseDto(GENERIC_MESSAGE);
    }

    @Override
    public ResetPasswordResponseDto resetPassword(String token, String newPassword) {
        // TODO
        return null;
    }

    protected PasswordResetToken createTokenForUser(User user) {
        String rawToken = tokenGenerator.generateToken();

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setToken(rawToken);
        token.setUsed(false);
        token.setExpiresAt(Instant.now().plus(TOKEN_TTL));

        log.debug("Created password reset token for user id={}", user.getId());
        return token;
    }
}
