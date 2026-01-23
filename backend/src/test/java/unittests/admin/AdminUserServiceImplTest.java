package unittests.admin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.admin.UserSearchResultDto;
import ticketline.application.admin.AdminUserServiceImpl;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.application.email.EmailService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminUserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordResetService passwordResetService;

    @Mock
    EmailService emailService;

    AdminUserServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new AdminUserServiceImpl(userRepository, passwordResetService, emailService);
    }

    @Test
    void search_requiresFiltersOrShowAll() {
        List<UserSearchResultDto> results = service.search("", "", "", false);
        assertEquals(0, results.size());
    }

    @Test
    void search_filtersRoleAndStatus() {
        User adminActive = new User();
        adminActive.setRole("ADMIN");
        adminActive.setActivationPending(false);
        adminActive.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(10));
        adminActive.setEmail("admin1@example.com");

        User adminInactive = new User();
        adminInactive.setRole("ADMIN");
        adminInactive.setActivationPending(true);
        adminInactive.setEmail("admin2@example.com");

        User customerActive = new User();
        customerActive.setRole("CUSTOMER");
        customerActive.setActivationPending(false);
        customerActive.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(5));
        customerActive.setEmail("user@example.com");

        when(userRepository.searchAdminUsers(anyString(), anyString()))
            .thenReturn(List.of(adminActive, adminInactive, customerActive));

        List<UserSearchResultDto> results = service.search("", "ADMIN", "ACTIVE", false);

        assertEquals(1, results.size());
        assertEquals("ADMIN", results.get(0).getRole());
        assertTrue(results.get(0).isActive());
    }

    @Test
    void search_partialEmailMatch_isCaseInsensitive() {
        User user1 = new User();
        user1.setEmail("Test@Example.com");
        user1.setRole("CUSTOMER");
        user1.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(2));

        User user2 = new User();
        user2.setEmail("other@example.com");
        user2.setRole("CUSTOMER");
        user2.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(2));

        when(userRepository.searchAdminUsers(anyString(), anyString()))
            .thenReturn(List.of(user1, user2));

        List<UserSearchResultDto> results = service.search("tEsT", "", "", false);

        assertEquals(1, results.size());
        assertEquals("Test@Example.com", results.get(0).getEmail());
    }

    @Test
    void search_statusLockedFiltersLockedUsers() {
        User lockedUser = new User();
        lockedUser.setEmail("locked@example.com");
        lockedUser.setRole("CUSTOMER");
        lockedUser.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(2));
        lockedUser.setLocked(true);

        User unlockedUser = new User();
        unlockedUser.setEmail("unlocked@example.com");
        unlockedUser.setRole("CUSTOMER");
        unlockedUser.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(2));
        unlockedUser.setLocked(false);

        when(userRepository.searchAdminUsers(anyString(), anyString()))
            .thenReturn(List.of(lockedUser, unlockedUser));

        List<UserSearchResultDto> results = service.search("", "", "LOCKED", false);

        assertEquals(1, results.size());
        assertTrue(results.get(0).isLocked());
    }

    @Test
    void lockUser_selfLockRejected() {
        User user = new User();
        user.setEmail("admin@example.com");
        when(userRepository.findById(1L)).thenReturn(user);

        assertThrows(IllegalArgumentException.class,
            () -> service.lockUser(1L, "ADMIN@example.com"));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void passwordReset_delegatesToService() {
        User user = new User();
        user.setEmail("user@example.com");
        when(userRepository.findById(2L)).thenReturn(user);

        service.requestPasswordReset(2L, "admin@example.com");

        verify(passwordResetService, times(1))
            .requestReset("user@example.com", ResetInitiator.ADMIN);
    }

    @Test
    void lockUser_invalidId_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class,
            () -> service.lockUser(99L, "admin@example.com"));
    }
}
