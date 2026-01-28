package unittests.admin;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.admin.AdminCreateUserServiceImpl;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.application.auth.validation.AuthFieldValidator;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;
import ticketline.infrastructure.security.registration.PasswordHasher;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminCreateUserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    UserMapper userMapper;

    @Mock
    PasswordResetService passwordResetService;

    @Mock
    AuthFieldValidator validator;

    @Mock
    PasswordHasher passwordHasher;

    AdminCreateUserServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new AdminCreateUserServiceImpl(
            userRepository, userMapper, passwordResetService, validator, passwordHasher
        );
    }

    @Test
    void create_whenEmailExists_throwsEmailAlreadyExists_andDoesNothingElse() {
        // given
        CreateUserRequestDto req = mock(CreateUserRequestDto.class);
        when(req.getEmail()).thenReturn("test@example.com");
        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(true);

        // when + then
        assertThrows(EmailAlreadyExistsException.class, () -> service.create(req));

        verify(validator, never()).validateUserFromAdmin(any());
        verify(passwordHasher, never()).hash(anyString());
        verify(userMapper, never()).toEntityFromAdminCreate(any(), anyString());
        verify(userRepository, never()).save(any(User.class));
        verify(passwordResetService, never()).requestReset(anyString(), any());
    }

    @Test
    void create_happyPath_savesUser_setsActivationPending_andRequestsReset() {
        // given
        CreateUserRequestDto req = mock(CreateUserRequestDto.class);
        when(req.getEmail()).thenReturn("new@example.com");

        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);

        // passwordHasher.hash(...) is called inside generatePassword()
        when(passwordHasher.hash(anyString())).thenReturn("hashedRandom");

        User user = new User();
        user.setEmail("new@example.com");

        // mapper should receive hashed password (your generatePassword returns hashed)
        when(userMapper.toEntityFromAdminCreate(eq(req), eq("hashedRandom"))).thenReturn(user);

        // when
        CreateUserResponseDto res = service.create(req);

        // then: validation called
        verify(validator, times(1)).validateUserFromAdmin(req);

        // then: password generated + hashed
        verify(passwordHasher, times(1)).hash(anyString());

        // then: mapping with hashed password
        verify(userMapper, times(1)).toEntityFromAdminCreate(req, "hashedRandom");

        // then: activationPending set
        assertTrue(user.isActivationPending());

        // then: saved
        verify(userRepository, times(1)).save(user);

        // then: reset requested
        verify(passwordResetService, times(1))
            .requestReset("new@example.com", ResetInitiator.ADMIN);

        // then: response

        assertEquals("User created. Reset email sent.", res.getMessage());
    }

    @Test
    void create_passesHashedPasswordToMapper_notPlainPassword() {
        // given
        CreateUserRequestDto req = mock(CreateUserRequestDto.class);
        when(req.getEmail()).thenReturn("x@y.com");
        when(userRepository.existsByEmailIgnoreCase("x@y.com")).thenReturn(false);

        when(passwordHasher.hash(anyString())).thenReturn("hashedRandom");

        User user = new User();
        user.setEmail("x@y.com");

        ArgumentCaptor<String> passwordCaptor = ArgumentCaptor.forClass(String.class);
        when(userMapper.toEntityFromAdminCreate(eq(req), passwordCaptor.capture())).thenReturn(user);

        // when
        service.create(req);

        // then
        assertEquals("hashedRandom", passwordCaptor.getValue());
        verify(passwordHasher, times(1)).hash(anyString());
    }
}
