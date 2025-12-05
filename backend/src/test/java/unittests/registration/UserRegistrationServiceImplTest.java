package unittests.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.registration.RegistrationRequestDto;
import ticketline.application.auth.registration.RegistrationResult;
import ticketline.application.auth.registration.RegistrationValidatorImpl;
import ticketline.application.auth.registration.UserRegistrationServiceImpl;

import ticketline.domain.model.User;

import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;
import ticketline.api.mapper.UserMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserRegistrationServiceImplTest {

    @Mock
    UserRepository userRepository;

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



    @Test
    void register_callsValidator() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(validator).validate(dto);
    }


    @Test
    void register_whenEmailExists_returnsCreatedFalse() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(true);

        RegistrationResult result = service.register(dto);

        assertFalse(result.isCreated());
        assertNull(result.getUser());

        verify(userRepository).existsByEmailIgnoreCase(dto.getEmail());
        verifyNoMoreInteractions(passwordHasher, userMapper, userRepository);
    }


    @Test
    void register_hashesPassword() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(passwordHasher).hash(dto.getPassword());
    }



    @Test
    void register_callsMapper() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(userMapper).toEntity(dto, "hashed");
    }


    @Test
    void register_savesUser() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        service.register(dto);

        verify(userRepository).save(mapped);
    }



    @Test
    void register_success_returnsCreatedTrueAndUser() {
        when(userRepository.existsByEmailIgnoreCase(dto.getEmail())).thenReturn(false);
        when(passwordHasher.hash(dto.getPassword())).thenReturn("hashed");

        User mapped = new User();
        when(userMapper.toEntity(dto, "hashed")).thenReturn(mapped);

        RegistrationResult result = service.register(dto);

        assertTrue(result.isCreated());
        assertEquals(mapped, result.getUser());
    }
}
