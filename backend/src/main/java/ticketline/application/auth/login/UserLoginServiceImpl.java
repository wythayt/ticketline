package ticketline.application.auth.login;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.application.auth.security.LoginAttemptService;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.JwtTokenizer;
import ticketline.infrastructure.security.registration.PasswordHasher;

import java.nio.CharBuffer;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Primary
@Service
public class UserLoginServiceImpl implements UserLoginService {
    private static final Logger LOG = LoggerFactory.getLogger(UserLoginServiceImpl.class);
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtTokenizer jwtTokenizer;
    private final LoginAttemptService attempts;
    private final EmailService mailSender;


    public UserLoginServiceImpl(UserRepository userRepository,
                                PasswordHasher passwordHasher,
                                JwtTokenizer jwtTokenizer,
                                LoginAttemptService attempts,
                                EmailService mailSender) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtTokenizer = jwtTokenizer;
        this.attempts = attempts;
        this.mailSender = mailSender;
    }

    @Override
    @Transactional
    public LoginResult login(LoginCommand cmd) {
        final String email = cmd.email();
        final char[] pw = cmd.password();

        Optional<User> opt = userRepository.findByEmailIgnoreCase(email);
        if (opt.isEmpty()) {
            LOG.warn("Login failed email={} r={}", mask(email), MDC.get("r"));
            return LoginResult.failure("Invalid credentials");
        }
        User user = opt.get();

        if (user.isDeleted()) {
            LOG.warn("Login for deleted user email={} r={}", mask(email), MDC.get("r"));
            return LoginResult.failure("Invalid credentials");
        }

        if (attempts.isLocked(user)) {
            String reason = user.getLockReason() != null ? user.getLockReason() : "Account locked";
            LOG.warn("Login attempt for locked user userId={} r={}", user.getId(), MDC.get("r"));
            return LoginResult.locked(reason);
        }

        boolean matches = passwordHasher.matches(CharBuffer.wrap(pw), user.getPasswordHash());
        if (!matches) {
            attempts.onFailure(user);
            if (attempts.isLocked(user)) {
                mailSender.sendAccountBecameLocked(user);
            }
            LOG.warn("Login failed userId={} r={}", user.getId(), MDC.get("r"));
            return LoginResult.failure("Invalid credentials");
        }

        List<String> roles = List.of(user.getRole());
        String token = jwtTokenizer.getAuthToken(user.getEmail(), roles, user.getTokenVersion());

        attempts.onSuccess(user);
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);

        MDC.put("userId", String.valueOf(user.getId()));
        LOG.info("Login success userId={} r={}", user.getId(), MDC.get("r"));

        return LoginResult.success(token, user);
    }

    private String mask(String email) {
        if (email == null) return "";
        int at = email.indexOf('@');
        if (at <= 1) return "***" + (at >= 0 ? email.substring(at) : "");
        return email.charAt(0) + "***" + email.substring(at);
    }
}
