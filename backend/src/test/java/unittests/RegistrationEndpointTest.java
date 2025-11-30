package unittests;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.RegistrationEndpoint;

import ticketline.api.dto.registration.RegistrationResponseDto;
import ticketline.api.mapper.UserMapper;
import ticketline.application.RegistrationResult;
import ticketline.application.UserRegistrationService;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;
import ticketline.infrastructure.exception.unchecked.ValidationException;
import ticketline.domain.model.User;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ticketline.api.RegistrationController.class)
public class RegistrationEndpointTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestBootApp {
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRegistrationService service;

    @Autowired
    private UserMapper userMapper;

    @TestConfiguration
    static class TestConfig {

        @Bean
        public UserRegistrationService userRegistrationService() {
            return Mockito.mock(UserRegistrationService.class);
        }

        @Bean
        public UserMapper userMapper() {
            return Mockito.mock(UserMapper.class);
        }
    }

    // ------------------------------------------------------------
    // 1) SUCCESS → 201 CREATED
    // ------------------------------------------------------------
    @Test
    void register_success_returns201() throws Exception {

        String json = """
            {
                "firstName":"John",
                "lastName":"Doe",
                "email":"john@example.com",
                "password":"Password123!",
                "phone":"+431234567"
            }
            """;

        // entity (id will be null because we don't persist here)
        User user = new User();

        RegistrationResult result = new RegistrationResult();
        result.setCreated(true);
        result.setUser(user);

        when(service.register(any())).thenReturn(result);

        // DTO we return from the mapper
        RegistrationResponseDto response = new RegistrationResponseDto();
        response.setId(42L);
        response.setMessage("User successfully registered");

        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(
                post("/api/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(42))
            .andExpect(jsonPath("$.message").value("User successfully registered"));
    }

    // ------------------------------------------------------------
    // 2) EMAIL EXISTS → 409 CONFLICT
    // ------------------------------------------------------------
    @Test
    void register_emailExists_returns409() throws Exception {

        String json = """
                {
                    "firstName":"John",
                    "lastName":"Doe",
                    "email":"john@example.com",
                    "password":"Password123!",
                    "phone":"+431234567"
                }
                """;

        when(service.register(any()))
            .thenThrow(new EmailAlreadyExistsException("john@example.com"));

        mockMvc.perform(
                post("/api/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EMAIL_EXISTS"))
            .andExpect(jsonPath("$.message").value("Email already exists: john@example.com"));
    }

    // ------------------------------------------------------------
    // 3) VALIDATION FAILED → 422 UNPROCESSABLE ENTITY
    // ------------------------------------------------------------
    @Test
    void register_validationError_returns422() throws Exception {

        String json = """
                {
                    "firstName":"",
                    "lastName":"Doe",
                    "email":"invalid",
                    "password":"123",
                    "phone":"wrong"
                }
                """;

        when(service.register(any()))
            .thenThrow(new ValidationException("email", "Invalid email format"));

        mockMvc.perform(
                post("/api/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
            .andExpect(jsonPath("$.field").value("email"))
            .andExpect(jsonPath("$.message").value("Invalid email format"));
    }
}
