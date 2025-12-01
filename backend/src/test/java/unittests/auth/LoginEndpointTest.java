package unittests.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ticketline.api.LoginEndpoint;
import ticketline.api.dto.login.LoginRequestDto;
import ticketline.application.LoginResult;
import ticketline.application.UserLoginService;
import ticketline.domain.model.User;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LoginEndpointTest {

    private MockMvc mockMvc;
    private UserLoginService loginService;

    @BeforeEach
    void setup() {
        loginService = Mockito.mock(UserLoginService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoginEndpoint(loginService))
            .build();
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

        mockMvc.perform(post("/api/login")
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

        mockMvc.perform(post("/api/login")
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

        mockMvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_returns204_but_intentionally_fails_until_implemented() throws Exception {
        mockMvc.perform(post("/api/logout"))
            .andExpect(status().isNoContent());
    }
}
