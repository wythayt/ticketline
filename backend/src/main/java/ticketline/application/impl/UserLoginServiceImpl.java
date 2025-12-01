package ticketline.application.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.application.security.LoginAttemptService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.JwtTokenizer;
import ticketline.infrastructure.security.registration.PasswordHasher;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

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
        // Guard: missing credentials -> fail without touching any collaborators
        if (dto == null || dto.getEmail() == null || dto.getEmail().isBlank()
            || dto.getPassword() == null || dto.getPassword().isEmpty()) {
            return LoginResult.failure("Invalid credentials");
        }

        final String email = dto.getEmail();
        final char[] pw = dto.getPassword() != null
            ? dto.getPassword().toString().toCharArray()
            : new char[0];

        // 1) find user
        Optional<User> opt = userRepository.findByEmailIgnoreCase(email);
        if (opt.isEmpty()) {
            return LoginResult.failure("Invalid credentials");
        }
        User user = opt.get();

        // 2) reject locked accounts
        if (attempts.isLocked(user)) {
            String reason = user.getLockReason() != null ? user.getLockReason() : "Account locked";
            return LoginResult.locked(reason);
        }

        // 3) verify password
        boolean matches = passwordHasher.matches(new String(pw), user.getPasswordHash());
        if (!matches) {
            attempts.onFailure(user);
            return LoginResult.failure("Invalid credentials");
        }

        // 4) mint JWT (versioned), notify attempts success
        List<String> roles = List.of(user.getRole());
        String token = jwtTokenizer.getAuthToken(user.getEmail(), roles, user.getTokenVersion());

        attempts.onSuccess(user);

        // 5) update last login timestamp
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);

        // 6) success
        return LoginResult.success(token, user);
    }
}
