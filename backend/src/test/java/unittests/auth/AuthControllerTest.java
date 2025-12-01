package unittests.auth;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.controller.AuthController;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.logout.LogoutService;
import ticketline.domain.model.User;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestBootApp {
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserLoginService loginService;

    @Autowired
    private LogoutService logoutService;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public UserLoginService userLoginService() {
            return Mockito.mock(UserLoginService.class);
        }

        @Bean
        public LogoutService logoutService() {
            return Mockito.mock(LogoutService.class);
        }
    }

    @Test
    void login_success_returns200WithToken() throws Exception {
        User u = new User();
        u.setFirstName("Jane");
        u.setLastName("Doe");
        u.setEmail("jane@example.com");
        u.setRole("CUSTOMER");

        when(loginService.login(any(LoginRequestDto.class)))
            .thenReturn(LoginResult.success("Bearer TOKEN123", u));

        String json = """
                {"email":"jane@example.com","password":"StrongPass1!"}
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("Bearer TOKEN123"))
            .andExpect(jsonPath("$.email").value("jane@example.com"))
            .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"));
    }

    @Test
    void login_locked_returns423() throws Exception {
        when(loginService.login(any(LoginRequestDto.class)))
            .thenReturn(LoginResult.locked("Too many attempts"));

        String json = """
                {"email":"jane@example.com","password":"StrongPass1!"}
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isLocked());
    }

    @Test
    void login_invalid_returns401() throws Exception {
        when(loginService.login(any(LoginRequestDto.class)))
            .thenReturn(LoginResult.failure("Invalid credentials"));

        String json = """
                {"email":"jane@example.com","password":"wrong"}
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_returns204() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
            .andExpect(status().isNoContent());

        // In @WebMvcTest, Authentication isn’t injected; controller only calls logout if auth present.
        verifyNoInteractions(logoutService);
    }
}
