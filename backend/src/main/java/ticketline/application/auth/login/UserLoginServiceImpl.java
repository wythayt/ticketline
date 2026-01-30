package ticketline.application.auth.login;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.application.auth.security.LoginAttemptService;
import ticketline.application.auth.security.LoginThrottleService;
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
    private static final String DUMMY_HASH =
        "$2a$10$7EqJtq98hPqEX7fNZaFWoO5d9qvsRtUj6pGvC/uMl81mBFvDyYb7e";
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtTokenizer jwtTokenizer;
    private final LoginAttemptService attempts;
    private final LoginThrottleService throttle;
    private final EmailService emailService;

    public UserLoginServiceImpl(UserRepository userRepository,
                                PasswordHasher passwordHasher,
                                JwtTokenizer jwtTokenizer,
                                LoginAttemptService attempts,
                                LoginThrottleService throttle,
                                EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtTokenizer = jwtTokenizer;
        this.attempts = attempts;
        this.throttle = throttle;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public LoginResult login(LoginCommand cmd) {
        final String email = cmd.email();
        final char[] pw = cmd.password();
        final LoginClient client = cmd.client();

        String ip = safe(client == null ? null : client.ip());
        String device = summarizeDevice(client == null ? null : client.device());

        if (email == null || email.isBlank() || pw == null || pw.length == 0) {
            boolean blocked = throttle.onFailure(client, mask(email));
            LOG.warn("Login failed email={} ip={} device={} r={}", mask(email), ip, device, MDC.get("r"));
            if (blocked) {
                return LoginResult.locked("Too many failed login attempts");
            }
            return LoginResult.failure("Invalid credentials");
        }

        if (throttle.isBlocked(client)) {
            LOG.warn("Login throttled email={} ip={} device={} r={}", mask(email), ip, device, MDC.get("r"));
            throttle.onFailure(client, mask(email));
            return LoginResult.locked("Too many failed login attempts");
        }

        Optional<User> opt = userRepository.findByEmailIgnoreCase(email);
        if (opt.isEmpty()) {
            passwordHasher.matches(CharBuffer.wrap(pw), DUMMY_HASH);
            boolean blocked = throttle.onFailure(client, mask(email));
            LOG.warn("Login failed email={} ip={} device={} r={}", mask(email), ip, device, MDC.get("r"));
            if (blocked) {
                return LoginResult.locked("Too many failed login attempts");
            }
            return LoginResult.failure("Invalid credentials");
        }
        User user = opt.get();

        if (user.isDeleted()) {
            LOG.warn("Login for deleted user email={} r={}", mask(email), MDC.get("r"));
            return LoginResult.failure("Invalid credentials");
        }

        if (attempts.isLocked(user)) {
            String reason = user.getLockReason() != null ? user.getLockReason() : "Account locked";
            LOG.warn("Login attempt for locked user userId={} ip={} device={} r={}", user.getId(), ip, device, MDC.get("r"));
            throttle.onFailure(client, mask(email));
            //emailService.sendAccountBecameLocked(user);
            return LoginResult.locked(reason);
        }

        boolean matches = passwordHasher.matches(CharBuffer.wrap(pw), user.getPasswordHash());
        if (!matches) {
            attempts.onFailure(user);
            boolean blocked = throttle.onFailure(client, mask(email));
            LOG.warn("Login failed userId={} ip={} device={} r={}", user.getId(), ip, device, MDC.get("r"));
            if (blocked) {
                return LoginResult.locked("Too many failed login attempts");
            }
            return LoginResult.failure("Invalid credentials");
        }

        List<String> roles = List.of(user.getRole());
        String token = jwtTokenizer.getAuthToken(user.getEmail(), roles, user.getTokenVersion());

        attempts.onSuccess(user);
        throttle.onSuccess(client);
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);

        MDC.put("userId", String.valueOf(user.getId()));
        LOG.info("Login success userId={} ip={} device={} r={}", user.getId(), ip, device, MDC.get("r"));

        return LoginResult.success(token, user);
    }

    private String mask(String email) {
        if (email == null) return "";
        int at = email.indexOf('@');
        if (at <= 1) return "***" + (at >= 0 ? email.substring(at) : "");
        return email.charAt(0) + "***" + email.substring(at);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String summarizeDevice(String device) {
        if (device == null || device.isBlank()) return "unknown";
        return device.length() > 120 ? device.substring(0, 117) + "..." : device;
    }
}
