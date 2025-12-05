package unittests.auth;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.auth.login.LoginResult;
import ticketline.application.auth.login.UserLoginServiceImpl;
import ticketline.application.auth.security.LoginAttemptService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.JwtTokenizer;
import ticketline.infrastructure.security.registration.PasswordHasher;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserLoginServiceImplTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final JwtTokenizer tokenizer = mock(JwtTokenizer.class);
    private final LoginAttemptService attempts = mock(LoginAttemptService.class);

    private final UserLoginServiceImpl service =
        new UserLoginServiceImpl(repo, hasher, tokenizer, attempts);

    @Test
    void login_success_emitsToken_resetsAttempts_updatesLastLogin() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("u@example.com");
        dto.setPassword("pw".toCharArray());

        User u = new User();
        u.setEmail("u@example.com");
        u.setPasswordHash("hash");
        u.setRole("CUSTOMER");
        u.setTokenVersion(0);

        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(attempts.isLocked(u)).thenReturn(false);
        when(hasher.matches("pw", "hash")).thenReturn(true);
        when(tokenizer.getAuthToken("u@example.com", List.of("CUSTOMER"), 0)).thenReturn("Bearer T");

        LoginResult r = service.login(dto);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getToken()).isEqualTo("Bearer T");
        assertThat(r.getEmail()).isEqualTo("u@example.com");
        assertThat(r.getRoles()).containsExactly("CUSTOMER");
        verify(attempts).onSuccess(u);
        verify(repo).save(argThat(saved ->
            saved.getLastLoginAt() != null && saved.getLastLoginAt().isBefore(OffsetDateTime.now().plusSeconds(1))
        ));
    }

    @Test
    void login_unknownUser_returnsFailure_withoutSideEffects() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("ghost@example.com");
        dto.setPassword("x".toCharArray());

        when(repo.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());

        LoginResult r = service.login(dto);

        assertThat(r.isSuccess()).isFalse();
        verifyNoInteractions(hasher, tokenizer, attempts);
    }

    @Test
    void login_locked_returnsLocked() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("u@example.com");
        dto.setPassword("pw".toCharArray());

        User u = new User();
        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(attempts.isLocked(u)).thenReturn(true);

        LoginResult r = service.login(dto);

        assertThat(r.isLocked()).isTrue();
        verifyNoInteractions(hasher, tokenizer);
    }

    @Test
    void login_wrongPassword_incrementsAttempts_noToken() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("u@example.com");
        dto.setPassword("bad".toCharArray());

        User u = new User();
        u.setEmail("u@example.com");
        u.setPasswordHash("hash");

        when(repo.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(u));
        when(attempts.isLocked(u)).thenReturn(false);
        when(hasher.matches("bad", "hash")).thenReturn(false);

        LoginResult r = service.login(dto);

        assertThat(r.isSuccess()).isFalse();
        verify(attempts).onFailure(u);
        verifyNoInteractions(tokenizer);
    }

    @Test
    void login_missingCredentials_returnsFailure() {
        LoginRequestDto dto = new LoginRequestDto();
        LoginResult r = service.login(dto);
        assertThat(r.isSuccess()).isFalse();
        verifyNoInteractions(repo, hasher, tokenizer, attempts);
    }
}
