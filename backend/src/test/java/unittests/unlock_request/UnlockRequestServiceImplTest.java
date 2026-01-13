package unittests.unlock_request;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.api.dto.unlock.UnlockResponseDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.application.email.EmailService;
import ticketline.application.unlock.UnlockRequestServiceImpl;
import ticketline.domain.model.UnlockRequest;
import ticketline.domain.model.User;
import ticketline.domain.repository.UnlockRequestRepository;
import ticketline.domain.repository.UserRepository;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UnlockRequestServiceImplTest {

    @Mock
    UnlockRequestRepository unlockRequestRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordResetService passwordResetService;

    @Mock
    AuthFieldValidatorImpl validator;

    @Mock
    EmailService emailService;

    @InjectMocks
    UnlockRequestServiceImpl service;

    private User lockedUser;
    private User unlockedUser;

    @BeforeEach
    void setUp() {
        lockedUser = new User();
        lockedUser.setEmail("user@test.com");
        lockedUser.setLocked(true);
        lockedUser.setFailedAttempts(5);
        lockedUser.setLockReason("Too many failed login attempts");
        lockedUser.setLockTimestamp(OffsetDateTime.now().minusMinutes(2));
        ReflectionTestUtils.setField(lockedUser, "id", 10L);


        unlockedUser = new User();
        unlockedUser.setEmail("free@test.com");
        unlockedUser.setLocked(false);
        unlockedUser.setFailedAttempts(0);
        ReflectionTestUtils.setField(unlockedUser, "id", 11L);
    }

    @Test
    void create_shouldCreateOpenRequest_whenUserExistsLocked_andNoOpenExists() {
        // given
        UnlockRequestCreateDto dto = new UnlockRequestCreateDto();
        dto.setEmail("user@test.com");

        when(userRepository.findByEmail("user@test.com"))
            .thenReturn(lockedUser);

        when(unlockRequestRepository.existsByUserIdAndStatus(anyLong(), eq(UnlockRequestStatus.OPEN)))
            .thenReturn(false);

        when(unlockRequestRepository.save(any(UnlockRequest.class)))
            .thenAnswer(inv -> inv.getArgument(0)); // return saved object

        // when
        UnlockResponseDto res = service.create(dto);

        // then
        assertNotNull(res);
        assertNotNull(res.getMessage());

        ArgumentCaptor<UnlockRequest> cap = ArgumentCaptor.forClass(UnlockRequest.class);
        verify(unlockRequestRepository).save(cap.capture());
        verify(emailService).sendUnlockConfirmationMail(any(User.class));

        UnlockRequest saved = cap.getValue();
        assertEquals("user@test.com", saved.getEmail());
        assertEquals(UnlockRequestStatus.OPEN, saved.getStatus());
    }

    @Test
    void create_shouldNotCreateDuplicate_whenOpenAlreadyExists() {
        // given
        UnlockRequestCreateDto dto = new UnlockRequestCreateDto();
        dto.setEmail("user@test.com");

        when(userRepository.findByEmail("user@test.com"))
            .thenReturn(lockedUser);

        when(unlockRequestRepository.existsByUserIdAndStatus(anyLong(), eq(UnlockRequestStatus.OPEN)))
            .thenReturn(true);

        UnlockRequest existing = new UnlockRequest();
        existing.setEmail("user@test.com");
        existing.setStatus(UnlockRequestStatus.OPEN);

        when(unlockRequestRepository.findFirstByUserIdAndStatusOrderByCreatedAtDesc(anyLong(), eq(UnlockRequestStatus.OPEN)))
            .thenReturn(existing);

        // when
        UnlockResponseDto res = service.create(dto);

        // then
        assertNotNull(res);
        verify(unlockRequestRepository, never()).save(any());
    }

    @Test
    void create_shouldNotCreate_whenUserNotLocked() {
        // given
        UnlockRequestCreateDto dto = new UnlockRequestCreateDto();
        dto.setEmail("free@test.com");

        when(userRepository.findByEmail("free@test.com"))
            .thenReturn(unlockedUser);

        // when
        UnlockResponseDto res = service.create(dto);

        // then
        assertNotNull(res);
        verify(unlockRequestRepository, never()).save(any());
    }

    @Test
    void create_shouldNotLeakInfo_whenUserNotFound() {
        // given
        UnlockRequestCreateDto dto = new UnlockRequestCreateDto();
        dto.setEmail("nope@test.com");

        when(userRepository.findByEmail("nope@test.com"))
            .thenReturn(null);

        // when
        UnlockResponseDto res = service.create(dto);

        // then
        assertNotNull(res);
        verify(unlockRequestRepository, never()).save(any());
    }

    @Test
    void list_shouldReturnDtos() {
        // given
        UnlockRequest r1 = new UnlockRequest();
        r1.setEmail("user@test.com");
        r1.setStatus(UnlockRequestStatus.OPEN);
        r1.setCreatedAt(OffsetDateTime.now().minusMinutes(3));
        r1.setUserId(10L);

        when(unlockRequestRepository.findAllByOrderByCreatedAtDesc())
            .thenReturn(List.of(r1));

        // userRepository.findAllById called with [999]
        when(userRepository.findAllById(anyList()))
            .thenReturn(List.of(lockedUser));

        // when
        List<UnlockRequestDto> out = service.list();

        // then
        assertEquals(1, out.size());
        UnlockRequestDto dto = out.getFirst();
        assertEquals("user@test.com", dto.getEmail());
        assertEquals(UnlockRequestStatus.OPEN, dto.getStatus());
        assertEquals("Too many failed login attempts", dto.getUserLockReason());
    }

    @Test
    void getById_shouldReturnDto() {
        // given
        UnlockRequest r = new UnlockRequest();
        r.setEmail("user@test.com");
        r.setStatus(UnlockRequestStatus.OPEN);
        r.setUserId(10L);

        when(unlockRequestRepository.findById(123L))
            .thenReturn(Optional.of(r));

        when(userRepository.findById(eq(Long.valueOf(10L))))
            .thenReturn(Optional.of(lockedUser));


        // when
        UnlockRequestDto dto = service.getById(123L);
        verify(userRepository).findById(Long.valueOf(10L));

        // then
        assertEquals("user@test.com", dto.getEmail());
        assertEquals(UnlockRequestStatus.OPEN, dto.getStatus());
        assertEquals("Too many failed login attempts", dto.getUserLockReason());
    }

    @Test
    void resolve_shouldUnlockUser_markRequestResolved_andSendReset() {
        // given
        UnlockRequest req = new UnlockRequest();
        req.setEmail("user@test.com");
        req.setStatus(UnlockRequestStatus.OPEN);
        req.setUserId(555L);

        when(unlockRequestRepository.findById(anyLong()))
            .thenReturn(Optional.of(req));

        when(userRepository.findById(Long.valueOf(555L)))
            .thenReturn(Optional.of(lockedUser));

        when(userRepository.save(any(User.class)))
            .thenAnswer(inv -> inv.getArgument(0));
        when(unlockRequestRepository.save(any(UnlockRequest.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        // when
        service.resolve(5L, "admin@google.com");

        assertSame(
            userRepository,
            ReflectionTestUtils.getField(service, "userRepository")
        );
        // then: user unlocked
        assertFalse(lockedUser.isLocked());
        assertEquals(0, lockedUser.getFailedAttempts());
        assertNull(lockedUser.getLockReason());
        assertNull(lockedUser.getLockTimestamp());

        // then: request resolved + audit fields set
        assertEquals(UnlockRequestStatus.RESOLVED, req.getStatus());
        assertNotNull(req.getResolvedAt());
        assertEquals("admin@google.com", req.getResolvedBy());

        // then: reset flow triggered
        verify(passwordResetService)
            .requestReset("user@test.com", ResetInitiator.ADMIN);
    }

    @Test
    void resolve_shouldBeIdempotent_whenAlreadyResolved() {
        // given
        UnlockRequest req = new UnlockRequest();
        req.setEmail("user@test.com");
        req.setStatus(UnlockRequestStatus.RESOLVED);

        when(unlockRequestRepository.findById(anyLong()))
            .thenReturn(Optional.of(req));

        // when
        service.resolve(6L, "admin@google.com");

        // then
        verify(userRepository, never()).save(any());
        verify(unlockRequestRepository, never()).save(any());
        verify(passwordResetService, never()).requestReset(anyString(), any());
    }


}
