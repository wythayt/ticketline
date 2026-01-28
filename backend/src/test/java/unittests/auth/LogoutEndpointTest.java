package unittests.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ticketline.api.endpoint.LogoutEndpoint;
import ticketline.application.auth.logout.LogoutService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LogoutEndpointTest {

    private MockMvc mockMvc;
    private LogoutService logoutService;

    @BeforeEach
    void setup() {
        logoutService = Mockito.mock(LogoutService.class);
        mockMvc = MockMvcBuilders
            .standaloneSetup(new LogoutEndpoint(logoutService))
            .build();
    }

    @Test
    void logout_withAuthorizationHeader_returns204_and_callsService() throws Exception {
        mockMvc.perform(post("/api/logout")
                .header("Authorization", "Bearer dummy.jwt.token"))
            .andExpect(status().isNoContent());

        verify(logoutService, times(1)).logout(anyString());
    }
}
