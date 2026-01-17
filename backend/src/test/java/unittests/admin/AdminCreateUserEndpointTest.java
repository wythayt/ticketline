package unittests.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.api.dto.admin.CreateUserResponseDto;
import ticketline.application.admin.AdminCreateUserService;
import ticketline.infrastructure.exception.unchecked.EmailAlreadyExistsException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminCreateUserEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    AdminCreateUserService adminCreateUserService;

    @Test
    void create_returns201_andResponseBody() throws Exception {
        // given
        CreateUserRequestDto req = new CreateUserRequestDto();
        req.setFirstName("Max");
        req.setLastName("Mustermann");
        req.setEmail("max@example.com");
        req.setRole("ADMIN");

        CreateUserResponseDto res = new CreateUserResponseDto(123L, "User created. Reset email sent.");
        when(adminCreateUserService.create(any(CreateUserRequestDto.class))).thenReturn(res);

        // when + then
        mockMvc.perform(post("/api/admin/create-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(123))
            .andExpect(jsonPath("$.message").value("User created. Reset email sent."));

        verify(adminCreateUserService, times(1)).create(any(CreateUserRequestDto.class));
    }

    @Test
    void create_whenEmailAlreadyExists_returns409() throws Exception {
        // given
        CreateUserRequestDto req = new CreateUserRequestDto();
        req.setFirstName("Max");
        req.setLastName("Mustermann");
        req.setEmail("max@example.com");
        req.setRole("USER");

        when(adminCreateUserService.create(any(CreateUserRequestDto.class)))
            .thenThrow(new EmailAlreadyExistsException("max@example.com"));

        // when + then
        mockMvc.perform(post("/api/admin/create-user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isConflict());

        verify(adminCreateUserService, times(1)).create(any(CreateUserRequestDto.class));
    }
}
