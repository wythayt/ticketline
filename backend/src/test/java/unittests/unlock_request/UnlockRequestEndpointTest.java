package unittests.unlock_request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.application.unlock.UnlockRequestService;
import ticketline.api.endpoint.UnlockRequestEndpoint;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockResponseDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class UnlockRequestEndpointTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean UnlockRequestService unlockRequestService;

    @Test
    void create_shouldReturn201_andBody_andCallService() throws Exception {
        // given
        UnlockRequestCreateDto dto = new UnlockRequestCreateDto();
        dto.setEmail("user@test.com");
        UnlockResponseDto response = new UnlockResponseDto();


        when(unlockRequestService.create(any(UnlockRequestCreateDto.class)))
            .thenReturn(response);

        // when + then
        mockMvc.perform(post("/api/unlock-requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(unlockRequestService).create(any(UnlockRequestCreateDto.class));
    }

    @Test
    void create_shouldReturn415_whenNoJsonContentType() throws Exception {
        mockMvc.perform(post("/api/unlock-requests")
                .content("whatever"))
            .andExpect(status().isUnsupportedMediaType());
    }
}
