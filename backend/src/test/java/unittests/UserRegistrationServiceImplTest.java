package unittests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.application.RegistrationResult;
import ticketline.application.impl.RegistrationValidatorImpl;
import ticketline.application.impl.UserRegistrationServiceImpl;

import ticketline.domain.model.User;
import ticketline.domain.repository.IUserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;
import ticketline.api.mapper.UserMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserRegistrationServiceImplTest {

    @Mock
    IUserRepository userRepository;

    @Mock
    PasswordHasher passwordHasher;

    @Mock
    UserMapper userMapper;

    @Mock
    RegistrationValidatorImpl validator;

    @InjectMocks
    UserRegistrationServiceImpl service;

    RegistrationRequestDto dto;

    @BeforeEach
    void setUp() {
        dto = new RegistrationRequestDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPassword("Password123!");
    }


    // ---------------------------------------------------------
    // 1. VALIDATOR IS CALLED
    // ---------------------------------------------------------
    @Test
    void register_callsValidator() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(validator).validate(dto);
    }


    // ---------------------------------------------------------
    // 2. EMAIL EXISTS -> created = false, user = null
    // ---------------------------------------------------------
    @Test
    void register_whenEmailExists_returnsCreatedFalse() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        RegistrationResult result = service.register(dto);

        assertFalse(result.isCreated());
        assertNull(result.getUser());

        verify(userRepository).existsByEmail(dto.getEmail());
        verifyNoMoreInteractions(passwordHasher, userMapper, userRepository);
    }


    // ---------------------------------------------------------
    // 3. PASSWORD HASHING
    // ---------------------------------------------------------
    @Test
    void register_hashesPassword() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(passwordHasher).hash(dto.getPassword());
    }


    // ---------------------------------------------------------
    // 4. MAPPER IS CALLED
    // ---------------------------------------------------------
    @Test
    void register_callsMapper() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(userMapper).toEntity(dto, "hashed");
    }


    // ---------------------------------------------------------
    // 5. USER IS SAVED
    // ---------------------------------------------------------
    @Test
    void register_savesUser() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(userRepository).save(mapped);
    }


    // ---------------------------------------------------------
    // 6. SUCCESS CASE -> created = true, saved user returned
    // ---------------------------------------------------------
    @Test
    void register_success_returnsCreatedTrueAndUser() {
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        RegistrationResult result = service.register(dto);

        assertTrue(result.isCreated());
        assertEquals(mapped, result.getUser());
    }
}
