package unittests.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.dto.admin.UserSearchResultDto;
import ticketline.application.admin.AdminUserService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminUserEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    AdminUserService adminUserService;

    @Test
    void search_returns200_andInvokesService() throws Exception {
        UserSearchResultDto dto = new UserSearchResultDto();
        dto.setId(1L);
        dto.setEmail("user@example.com");
        when(adminUserService.search(eq("user"), eq("ADMIN"), eq("ACTIVE"), eq(false)))
            .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/admin/users")
                .param("emailLike", "user")
                .param("role", "ADMIN")
                .param("status", "ACTIVE")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        verify(adminUserService, times(1))
            .search("user", "ADMIN", "ACTIVE", false);
    }

    @Test
    void lock_returns200_andInvokesService() throws Exception {
        mockMvc.perform(post("/api/admin/users/10/lock"))
            .andExpect(status().isOk());

        verify(adminUserService, times(1)).lockUser(10L, null);
    }

    @Test
    void unlock_returns200_andInvokesService() throws Exception {
        mockMvc.perform(post("/api/admin/users/11/unlock"))
            .andExpect(status().isOk());

        verify(adminUserService, times(1)).unlockUser(11L, null);
    }

    @Test
    void passwordReset_returns200_andInvokesService() throws Exception {
        mockMvc.perform(post("/api/admin/users/12/password-reset"))
            .andExpect(status().isOk());

        verify(adminUserService, times(1)).requestPasswordReset(12L, null);
    }
}
