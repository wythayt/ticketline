package unittests.unlock_request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.application.unlock.UnlockRequestService;
import ticketline.api.dto.unlock.UnlockRequestDto;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.security.Principal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminUnlockRequestEndpointTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean UnlockRequestService unlockRequestService;

    @Test
    void list_shouldReturn200_andJsonArray_andCallService() throws Exception {
        // given
        UnlockRequestDto dto1 = new UnlockRequestDto();
        UnlockRequestDto dto2 = new UnlockRequestDto();

        when(unlockRequestService.list(0, 10, null, null, org.springframework.data.domain.Sort.Direction.DESC))
            .thenReturn(new PageImpl<>(List.of(dto1, dto2), PageRequest.of(0, 10), 2));

        // when + then
        mockMvc.perform(get("/api/admin/unlock-requests"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2));

        verify(unlockRequestService).list(0, 10, null, null, org.springframework.data.domain.Sort.Direction.DESC);
        verifyNoMoreInteractions(unlockRequestService);
    }

    @Test
    void getById_shouldReturn200_andJsonObject_andCallService() throws Exception {
        // given
        UnlockRequestDto dto = new UnlockRequestDto();
        when(unlockRequestService.getById(10L)).thenReturn(dto);

        // when + then
        mockMvc.perform(get("/api/admin/unlock-requests/10"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(unlockRequestService).getById(10L);
        verifyNoMoreInteractions(unlockRequestService);
    }

    @Test
    void getById_shouldReturn400_whenIdIsNotALong() throws Exception {
        mockMvc.perform(get("/api/admin/unlock-requests/not-a-number"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(unlockRequestService);
    }

    @Test
    void resolve_shouldReturn200_andCallServiceWithPrincipalName() throws Exception {
        Principal principal = () -> "admin@google.com";
        // when + then
        mockMvc.perform(post("/api/admin/unlock-requests/5/resolve")
                .principal(principal))
            .andExpect(status().isOk())
            .andExpect(content().string(""));

        verify(unlockRequestService).resolve(5L, "admin@google.com");
        verifyNoMoreInteractions(unlockRequestService);
    }

    @Test
    void resolve_shouldReturn400_whenIdIsNotALong() throws Exception {
        mockMvc.perform(post("/api/admin/unlock-requests/nope/resolve")
                .with(user("admin@google.com")))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(unlockRequestService);
    }
}
