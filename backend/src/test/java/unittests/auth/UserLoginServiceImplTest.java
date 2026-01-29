package unittests.auth;

import org.junit.jupiter.api.Test;
import ticketline.application.auth.login.LoginCommand;
import ticketline.application.auth.login.LoginClient;
import ticketline.application.auth.login.LoginResult;
import ticketline.application.auth.login.UserLoginServiceImpl;
import ticketline.application.auth.security.LoginAttemptService;
import ticketline.application.auth.security.LoginThrottleService;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.JwtTokenizer;
import ticketline.infrastructure.security.registration.PasswordHasher;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class UserLoginServiceImplTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final JwtTokenizer tokenizer = mock(JwtTokenizer.class);
    private final LoginAttemptService attempts = mock(LoginAttemptService.class);
    private final LoginThrottleService throttle = mock(LoginThrottleService.class);
    private final EmailService emailService = mock(EmailService.class);

    private final UserLoginServiceImpl service =
        new UserLoginServiceImpl(repo, hasher, tokenizer, attempts, throttle, emailService);

    @Test
    void login_success_emitsToken_resetsAttempts_updatesLastLogin() {
        LoginCommand cmd = new LoginCommand("u@example.com", "pw".toCharArray(), new LoginClient("1.1.1.1", "ua"));

        User u = new User();
        u.setEmail("u@example.com");
        u.setPasswordHash("hash");
        u.setRole("CUSTOMER");
        u.setTokenVersion(0);

        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(throttle.isBlocked(any())).thenReturn(false);
        when(throttle.onFailure(any(), any())).thenReturn(false);
        when(attempts.isLocked(u)).thenReturn(false);
        when(hasher.matches(argThat(cs -> cs != null && cs.toString().equals("pw")), eq("hash"))).thenReturn(true);
        when(tokenizer.getAuthToken("u@example.com", List.of("CUSTOMER"), 0)).thenReturn("Bearer T");

        LoginResult r = service.login(cmd);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getToken()).isEqualTo("Bearer T");
        assertThat(r.getEmail()).isEqualTo("u@example.com");
        assertThat(r.getRoles()).containsExactly("CUSTOMER");
        verify(attempts).onSuccess(u);
        verify(repo).save(argThat(saved ->
            saved.getLastLoginAt() != null && saved.getLastLoginAt().isBefore(OffsetDateTime.now().plusSeconds(1))
        ));
        verify(throttle).onSuccess(any());
    }

    @Test
    void login_unknownUser_returnsFailure_withoutSideEffects() {
        LoginCommand cmd = new LoginCommand("ghost@example.com", "x".toCharArray(), new LoginClient("1.1.1.1", "ua"));

        when(repo.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());
        when(throttle.isBlocked(any())).thenReturn(false);
        when(throttle.onFailure(any(), any())).thenReturn(false);

        LoginResult r = service.login(cmd);

        assertThat(r.isSuccess()).isFalse();
        verify(hasher).matches(any(), any());
        verifyNoInteractions(tokenizer, attempts);
    }

    @Test
    void login_unknownUser_throttleBlocks_returnsLocked() {
        LoginCommand cmd = new LoginCommand("ghost@example.com", "x".toCharArray(), new LoginClient("1.1.1.1", "ua"));

        when(repo.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());
        when(throttle.isBlocked(any())).thenReturn(false);
        when(throttle.onFailure(any(), any())).thenReturn(true);

        LoginResult r = service.login(cmd);

        assertThat(r.isLocked()).isTrue();
    }

    @Test
    void login_locked_returnsLocked() {
        LoginCommand cmd = new LoginCommand("u@example.com", "pw".toCharArray(), new LoginClient("1.1.1.1", "ua"));

        User u = new User();
        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(throttle.isBlocked(any())).thenReturn(false);
        when(attempts.isLocked(u)).thenReturn(true);

        LoginResult r = service.login(cmd);

        assertThat(r.isLocked()).isTrue();
        verifyNoInteractions(hasher, tokenizer);
        verify(emailService).sendAccountBecameLocked(u);
    }

    @Test
    void login_wrongPassword_incrementsAttempts_noToken() {
        LoginCommand cmd = new LoginCommand("u@example.com", "bad".toCharArray(), new LoginClient("1.1.1.1", "ua"));

        User u = new User();
        u.setEmail("u@example.com");
        u.setPasswordHash("hash");

        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(throttle.isBlocked(any())).thenReturn(false);
        when(throttle.onFailure(any(), any())).thenReturn(false);
        when(attempts.isLocked(u)).thenReturn(false);
        when(hasher.matches(argThat(cs -> cs != null && cs.toString().equals("bad")), eq("hash"))).thenReturn(false);

        LoginResult r = service.login(cmd);

        assertThat(r.isSuccess()).isFalse();
        verify(attempts).onFailure(u);
        verifyNoInteractions(tokenizer);
    }

    @Test
    void login_missingCredentials_returnsFailure() {
        LoginCommand cmd = new LoginCommand(null, new char[0], new LoginClient("1.1.1.1", "ua"));
        when(throttle.isBlocked(any())).thenReturn(false);
        when(throttle.onFailure(any(), any())).thenReturn(false);
        LoginResult r = service.login(cmd);
        assertThat(r.isSuccess()).isFalse();
        verifyNoInteractions(hasher, tokenizer, attempts);
    }
}
