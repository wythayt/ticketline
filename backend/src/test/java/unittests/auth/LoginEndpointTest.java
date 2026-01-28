package unittests.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ticketline.api.endpoint.LoginEndpoint;
import ticketline.api.mapper.LoginHttpMapper;
import ticketline.application.auth.login.LoginResult;
import ticketline.application.auth.login.UserLoginService;
import ticketline.application.auth.validation.AuthFieldValidator;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.domain.model.User;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LoginEndpointTest {
    private MockMvc mockMvc;
    private UserLoginService loginService;
    private final AuthFieldValidator validator = new AuthFieldValidatorImpl();
    private final LoginHttpMapper mapper = new LoginHttpMapper();

    @BeforeEach
    void setup() {
        loginService = Mockito.mock(UserLoginService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoginEndpoint(loginService, validator, mapper))
            .build();
    }

    @Test
    void login_success_returns200WithToken() throws Exception {
        User u = new User();
        u.setFirstName("Jane");
        u.setLastName("Doe");
        u.setEmail("jane@example.com");
        u.setRole("CUSTOMER");

        when(loginService.login(any(ticketline.application.auth.login.LoginCommand.class)))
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
        when(loginService.login(any(ticketline.application.auth.login.LoginCommand.class)))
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
        when(loginService.login(any(ticketline.application.auth.login.LoginCommand.class)))
            .thenReturn(LoginResult.failure("Invalid credentials"));

        String json = """
                {"email":"jane@example.com","password":"Wrong1234!"}
            """;

        mockMvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isUnauthorized());
    }
}
