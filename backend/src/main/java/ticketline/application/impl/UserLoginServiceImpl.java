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
        // 1) find user by email (case-insensitive)
        User user = userRepository.findByEmailIgnoreCase(dto.getEmail()).orElse(null);
        if (user == null) {
            return LoginResult.failure("Invalid credentials");
        }

        // 2) reject locked accounts (no locking now, just honor the flags)
        if (user.isLocked()) {
            String reason = user.getLockReason() != null ? user.getLockReason() : "Account locked";
            return LoginResult.locked(reason);
        }

        // 3) verify password
        if (!passwordHasher.matches(dto.getPassword(), user.getPasswordHash())) {
            int before = user.getFailedAttempts();
            attempts.onFailure(user);
            if (before + 1 >= 5) {
                return LoginResult.locked("Too many failed login attempts");
            }
            return LoginResult.failure("Invalid credentials");
        }

        // 4) mint JWT (single role string from entity)
        attempts.onSuccess(user);
        List<String> roles = List.of(user.getRole());
        String token = jwtTokenizer.getAuthToken(user.getEmail(), roles);

        // 5) update last login timestamp
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);

        // 6) return result (LoginResult.success will set email/roles from user)
        return LoginResult.success(token, user);
    }

}
