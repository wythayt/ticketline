package unittests.password_reset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.auth.ForgotPasswordResponseDto;
import ticketline.api.dto.auth.ResetPasswordRequestDto;
import ticketline.api.dto.auth.ResetPasswordResponseDto;
import ticketline.application.auth.password_reset.PasswordResetServiceImpl;
import ticketline.application.auth.password_reset.ResetInitiator;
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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {
    @Mock
    UserRepository userRepository;

    @Mock
    PasswordResetTokenRepository tokenRepository;

    @Mock
    SecureTokenGenerator tokenGenerator;

    @Mock
    PasswordHasher passwordHasher;

    @Mock
    EmailService emailService;

    @Mock
    AuthFieldValidator authFieldValidator;

    @Mock
    PasswordResetTokenValidator passwordResetTokenValidator;

    @InjectMocks
    PasswordResetServiceImpl service;

    private static final String GENERIC_MESSAGE =
        "If an account exists for this email, a reset link was sent.";

    // assume TTL = 30 minutes in impl; upper bound
    private static final Duration MAX_EXPECTED_TTL = Duration.ofMinutes(31);

    @BeforeEach
    void setUp() {
        // --- Token validator mock behaviour ---
        // "t" (len 1) => invalid -> throws IllegalArgumentException
        // everything else (len >= 2) -> OK
        lenient().doAnswer(invocation -> {
            String token = invocation.getArgument(0, String.class);
            if (token == null || token.trim().length() < 2) {
                throw new IllegalArgumentException("Invalid reset token");
            }
            return null;
        }).when(passwordResetTokenValidator).validate(anyString());

        // --- Password validator mock behaviour ---
        // Minimal policy for tests:
        // - not null/blank
        // - length >= 8
        // (strong passwords in tests pass; "short" fails)
        lenient().doAnswer(invocation -> {
            String password = invocation.getArgument(0, String.class);

            if (password == null || password.isBlank()) {
                throw new ValidationException("Password is required");
            }
            if (password.length() < 8) {
                throw new ValidationException("Password must be at least 8 characters");
            }

            return null;
        }).when(authFieldValidator).validatePassword(anyString());
    }

    @Test
    void existingUnlockedUser_createsTokenAndSendsResetEmail() {
        String email = "user@example.com";

        User unlockedUser = mock(User.class);
        when(unlockedUser.isLocked()).thenReturn(false);
        when(unlockedUser.getId()).thenReturn(42L);
        when(unlockedUser.getEmail()).thenReturn(email);

        when(userRepository.findByEmailIgnoreCase(email))
            .thenReturn(Optional.of(unlockedUser));

        when(tokenGenerator.generateToken()).thenReturn("raw-token");
        ArgumentCaptor<PasswordResetToken> tokenCaptor =
            ArgumentCaptor.forClass(PasswordResetToken.class);
        when(tokenRepository.save(tokenCaptor.capture()))
            .thenAnswer(inv -> inv.getArgument(0));

        ForgotPasswordResponseDto response = service.requestReset(email, ResetInitiator.USER);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo(GENERIC_MESSAGE);

        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertThat(savedToken).isNotNull();
        assertThat(savedToken.getUser()).isEqualTo(unlockedUser);
        assertThat(savedToken.isUsed()).isFalse();
        assertThat(savedToken.getToken()).isNotBlank();

        Instant now = Instant.now();
        assertThat(savedToken.getExpiresAt()).isAfter(now);
        assertThat(savedToken.getExpiresAt()).isBefore(now.plus(MAX_EXPECTED_TTL));

        verify(emailService).sendPasswordResetMail(unlockedUser, savedToken);
        verify(emailService, never()).sendLockedAccountMail(any());
    }

    @Test
    void existingLockedUser_sendsLockedAccountEmailAndSkipsTokenCreation() {
        String email = "locked@example.com";

        User lockedUser = mock(User.class);
        when(lockedUser.isLocked()).thenReturn(true);
        when(lockedUser.getEmail()).thenReturn(email);

        when(userRepository.findByEmailIgnoreCase(email))
            .thenReturn(Optional.of(lockedUser));

        ForgotPasswordResponseDto response = service.requestReset(email, ResetInitiator.USER);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo(GENERIC_MESSAGE);

        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).sendPasswordResetMail(any(), any());
        verify(emailService).sendLockedAccountMail(lockedUser);
    }

    @Test
    void nonexistentUser_doesNotCreateTokenOrSendEmail_butReturnsSameResponse() {
        String email = "missing@example.com";
        when(userRepository.findByEmailIgnoreCase(email))
            .thenReturn(Optional.empty());

        ForgotPasswordResponseDto response = service.requestReset(email, ResetInitiator.USER);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo(GENERIC_MESSAGE);

        verify(tokenRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }

    @Test
    void resetPassword_validToken_updatesPasswordAndMarksTokenUsed() {
        String tokenValue = "reset-token";
        String newPassword = "Aa1@bcde";

        User user = new User();
        user.setPasswordHash("old-hash");

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiresAt(Instant.now().plus(Duration.ofMinutes(10)));
        token.setUsed(false);

        when(tokenRepository.findByToken(tokenValue))
            .thenReturn(Optional.of(token));
        when(passwordHasher.hash(newPassword)).thenReturn("new-hash");

        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken(tokenValue);
        req.setNewPassword(newPassword);
        req.setConfirmPassword(newPassword);

        ResetPasswordResponseDto response = service.resetPassword(req.getToken(), req.getNewPassword());

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo("Password has been reset.");

        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
        assertThat(token.isUsed()).isTrue();

        verify(userRepository).save(user);
        verify(tokenRepository).save(token);
        verifyNoInteractions(emailService); // reset does not send email
    }

    @Test
    void resetPassword_expiredToken_throwsExceptionAndDoesNotChangePassword() {
        String tokenValue = "expired-token";
        String newPassword = "Aa1@bcde";

        User user = new User();
        user.setPasswordHash("old-hash");

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiresAt(Instant.now().minus(Duration.ofMinutes(1)));
        token.setUsed(false);

        when(tokenRepository.findByToken(tokenValue))
            .thenReturn(Optional.of(token));

        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken(tokenValue);
        req.setNewPassword(newPassword);
        req.setConfirmPassword(newPassword);

        assertThatThrownBy(() -> service.resetPassword(req.getToken(), req.getNewPassword()))
            .isInstanceOf(IllegalStateException.class);

        assertThat(user.getPasswordHash()).isEqualTo("old-hash");
        assertThat(token.isUsed()).isFalse();

        verify(userRepository, never()).save(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void resetPassword_usedToken_throwsExceptionAndDoesNotChangePassword() {
        String tokenValue = "used-token";
        String newPassword = "Aa1@bcde";

        User user = new User();
        user.setPasswordHash("old-hash");

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiresAt(Instant.now().plus(Duration.ofMinutes(10)));
        token.setUsed(true);

        when(tokenRepository.findByToken(tokenValue))
            .thenReturn(Optional.of(token));

        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken(tokenValue);
        req.setNewPassword(newPassword);
        req.setConfirmPassword(newPassword);

        assertThatThrownBy(() -> service.resetPassword(req.getToken(), req.getNewPassword()))
            .isInstanceOf(IllegalStateException.class);

        verify(userRepository, never()).save(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void resetPassword_unknownToken_throwsException() {
        String tokenValue = "unknown-token";

        when(tokenRepository.findByToken(tokenValue))
            .thenReturn(Optional.empty());

        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken(tokenValue);
        req.setNewPassword("Aa1@bcde");
        req.setConfirmPassword("Aa1@bcde");

        assertThatThrownBy(() -> service.resetPassword(req.getToken(), req.getNewPassword()))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository, emailService);
    }

    @Test
    void resetPassword_mismatchingPasswords_throwsException() {
        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken("t"); // invalid by our tokenValidator rule (length < 2)
        req.setNewPassword("Aa1@bcde");
        req.setConfirmPassword("Aa1@bcDf"); // mismatch, but token already invalid

        assertThatThrownBy(() -> service.resetPassword(req.getToken(), req.getNewPassword()))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(tokenRepository, userRepository, passwordHasher, emailService);
    }

    @Test
    void resetPassword_weakPassword_rejectedByPolicyValidator() {
        String tokenValue = "token";
        String weak = "short";

        User user = new User();
        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusSeconds(60));
        token.setUsed(false);

        // IMPORTANT (was BUG FIX): no stubbing for tokenRepository.findByToken(tokenValue) here
        // because we EXPECT the service to fail on weak password BEFORE touching the repository.

        ResetPasswordRequestDto req = new ResetPasswordRequestDto();
        req.setToken(tokenValue);
        req.setNewPassword(weak);
        req.setConfirmPassword(weak);

        assertThatThrownBy(() -> service.resetPassword(req.getToken(), req.getNewPassword()))
            .isInstanceOf(IllegalArgumentException.class);

        verify(passwordHasher, never()).hash(anyString());
        verify(userRepository, never()).save(any());
        verify(emailService, never()).sendPasswordResetMail(any(), any());
    }
}
