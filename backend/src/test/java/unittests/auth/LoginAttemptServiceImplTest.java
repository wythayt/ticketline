package unittests.auth;

import org.junit.jupiter.api.Test;
import ticketline.application.auth.security.LoginAttemptServiceImpl;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LoginAttemptServiceImplTest {

    private final UserRepository repo = mock(UserRepository.class);
    private final EmailService emailService = mock(EmailService.class);
    private final LoginAttemptServiceImpl svc = new LoginAttemptServiceImpl(repo, emailService);

    @Test
    void onFailure_increments_untilLockAtFive() {
        User u = new User();
        IntStream.range(0, 4).mapToObj(i -> u).forEach(svc::onFailure);
        assertThat(u.getFailedAttempts()).isEqualTo(4);
        assertThat(u.isLocked()).isFalse();

        svc.onFailure(u);
        assertThat(u.getFailedAttempts()).isEqualTo(5);
        assertThat(u.isLocked()).isTrue();
        assertThat(u.getLockReason()).containsIgnoringCase("too many");
        assertThat(u.getLockTimestamp()).isNotNull();

        verify(repo, atLeastOnce()).save(u);
    }

    @Test
    void onSuccess_resets_andUnlocks() {
        User u = new User();
        u.setFailedAttempts(3);
        u.setLocked(true);
        u.setLockReason("X");

        svc.onSuccess(u);

        assertThat(u.getFailedAttempts()).isZero();
        assertThat(u.isLocked()).isFalse();
        assertThat(u.getLockReason()).isNull();
        assertThat(u.getLockTimestamp()).isNull();
        verify(repo).save(u);
    }

    @Test
    void isLocked_true_ifLockedFlag_orLockedUntilFuture() {
        User u = new User();
        u.setLocked(false);
        assertThat(svc.isLocked(u)).isFalse();

        u.setLocked(true);
        assertThat(svc.isLocked(u)).isTrue();
    }
}
