package ticketline.application.auth.password_reset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;
import ticketline.application.auth.validation.AuthFieldValidator;
import ticketline.application.auth.validation.PasswordResetTokenValidator;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.unchecked.ValidationException;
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

    private final AuthFieldValidator authFieldValidator;
    private final PasswordResetTokenValidator tokenValidator;

    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    SecureTokenGenerator tokenGenerator,
                                    PasswordHasher passwordHasher,
                                    EmailService mailSender,
                                    AuthFieldValidator authFieldValidator,
                                    PasswordResetTokenValidator tokenValidator) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordHasher = passwordHasher;
        this.mailSender = mailSender;
        this.authFieldValidator = authFieldValidator;
        this.tokenValidator = tokenValidator;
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
        } else if (!user.isLocked() && !user.isActivationPending() && initiator == ResetInitiator.USER) {
            log.info("Password reset requested for existing UNLOCKED user id={}, email={}, initiator={}",
                user.getId(), user.getEmail(), initiator);

            PasswordResetToken token = createTokenForUser(user);
            tokenRepository.save(token);
            mailSender.sendPasswordResetMail(user, token);
        } else if (user.isActivationPending() && initiator == ResetInitiator.USER) {
            log.info("Password reset requested for not active admin created user id={}, email={}, initiator={}",
                user.getId(), user.getEmail(), initiator);
            // no message because not activated account = no existing account
        } else if (user.isDeleted()) {
            log.info("Password reset requested for deleted user user id={}, email={}, initiator={}",
                user.getId(), user.getEmail(), initiator);
            // no message no existing account
        } else if (!user.isActivationPending() && initiator == ResetInitiator.ADMIN) {
            log.info("Password reset requested by ADMIN for user id={}, email={}",
                user.getId(), user.getEmail());

            PasswordResetToken token = createTokenForUser(user);
            tokenRepository.save(token);
            mailSender.sendPasswordResetAdminMail(user, token);
        } else if (user.isActivationPending() && initiator == ResetInitiator.ADMIN) {
            log.info("Password reset requested by ADMIN for ACTIVATION PENDING user id={}, email={}",
                user.getId(), user.getEmail());

            PasswordResetToken token = createTokenForUser(user);
            tokenRepository.save(token);
            mailSender.sendActivationPendingAdminMail(user, token);
        } else {
            log.warn("Unknown password reset initiator: {}", initiator);
        }

        // user always sees the same message
        return new ForgotPasswordResponseDto(GENERIC_MESSAGE);
    }

    @Override
    public ResetPasswordResponseDto resetPassword(String tokenValue, String newPassword) {
        // 1) Validate token format first – must fail before any repo calls when obviously invalid
        tokenValidator.validate(tokenValue);

        // 2) Re-use AuthFieldValidator for password strength
        try {
            authFieldValidator.validatePassword(newPassword);
        } catch (ValidationException ex) {
            // Service-level contract & unit tests expect IllegalArgumentException here
            log.warn("Password reset rejected due to invalid password: {}", ex.getMessage());
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }

        // 3) Load token (token + password ok)
        PasswordResetToken token = tokenRepository.findByToken(tokenValue)
            .orElseThrow(() -> {
                log.warn("Password reset requested with unknown token");
                return new IllegalArgumentException("Invalid reset token");
            });

        // 4) Token state checks (single-use, not expired)
        if (token.isUsed()) {
            log.warn("Attempt to reuse password reset token id={}", token.getId());
            throw new IllegalStateException("Reset token has already been used");
        }

        Instant now = Instant.now();
        if (token.getExpiresAt() == null || !token.getExpiresAt().isAfter(now)) {
            log.warn("Attempt to use expired password reset token id={}", token.getId());
            throw new IllegalStateException("Reset token has expired");
        }

        // 5) Update password as secure hash
        User user = token.getUser();
        String hashed = passwordHasher.hash(newPassword);
        user.setPasswordHash(hashed);
        if (user.isActivationPending()) {user.setActivationPending(false);}
        userRepository.save(user);

        // 6) Invalidate token (single-use)
        token.setUsed(true);
        tokenRepository.save(token);

        // 7) Log success (acceptance criteria)
        log.info("Password successfully reset for user id={}, token id={}", user.getId(), token.getId());

        return new ResetPasswordResponseDto("Password has been reset.");
    }

    @Override
    public long getRemainingSeconds(String tokenValue) {
        // 1) Validate token format first – same as resetPassword
        tokenValidator.validate(tokenValue);

        // 2) Load token
        PasswordResetToken token = tokenRepository.findByToken(tokenValue)
            .orElseThrow(() -> {
                log.warn("Remaining time requested with unknown token");
                return new IllegalArgumentException("Invalid reset token");
            });

        // 3) State checks (single-use, not expired)
        if (token.isUsed()) {
            log.warn("Remaining time requested for already used password reset token id={}", token.getId());
            throw new IllegalStateException("Reset token has already been used");
        }

        Instant now = Instant.now();
        Instant expiresAt = token.getExpiresAt();

        if (expiresAt == null || !expiresAt.isAfter(now)) {
            log.warn("Remaining time requested for expired password reset token id={}", token.getId());
            throw new IllegalStateException("Reset token has expired");
        }

        // 4) Compute remaining seconds (non-negative)
        long remaining = Duration.between(now, expiresAt).getSeconds();

        if (remaining < 0) {
            remaining = 0;
        }

        log.debug("Remaining time for password reset token id={} is {} seconds", token.getId(), remaining);
        return remaining;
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
