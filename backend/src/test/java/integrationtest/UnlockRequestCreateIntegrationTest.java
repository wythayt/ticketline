package integrationtest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockResponseDto;
import ticketline.domain.model.UnlockRequest;
import ticketline.domain.model.User;
import ticketline.domain.repository.UnlockRequestRepository;
import ticketline.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.List;


import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(classes = ticketline.BackendApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
class UnlockRequestCreateIntegrationTest {

    private static final String URL = "/api/unlock-requests";

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @Autowired
    UserRepository userRepository;
    @Autowired
    UnlockRequestRepository unlockRequestRepository;

    @BeforeEach
    void clean() {
        unlockRequestRepository.deleteAll();
    }

    private User createUser(String email, boolean locked) {
        User u = new User();
        u.setFirstName("Test");
        u.setLastName("User");
        u.setEmail(email);
        u.setPasswordHash("hashhashhash");
        u.setRole("CUSTOMER");

        u.setLocked(locked);
        u.setFailedAttempts(locked ? 5 : 0);

        if (locked) {
            u.setLockReason("Too many failed login attempts");
            u.setLockTimestamp(OffsetDateTime.now().minusMinutes(2));
        }
        return u;
    }

    @Test
    void create_shouldCreateRequest_whenUserExistsAndLocked() throws Exception {
        // given: locked user exists
        User u = createUser("user@test.com", true);
        userRepository.save(u);

        UnlockRequestCreateDto req = new UnlockRequestCreateDto();
        req.setEmail("user@test.com");

        // when
        String json = mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();

        UnlockResponseDto resp = om.readValue(json, UnlockResponseDto.class);

        // then: request created in DB
        assertThat(resp.getMessage()).isNotBlank();
        assertThat(unlockRequestRepository.findAll()).hasSize(1);

        UnlockRequest saved = unlockRequestRepository.findAll().getFirst();
        assertThat(saved.getEmail()).isEqualTo("user@test.com");
        assertThat(saved.getUserId()).isEqualTo(u.getId());
        assertThat(saved.getStatus().name()).isEqualTo("OPEN");

    }

    @Test
    void create_shouldNotLeakUserExistence_whenEmailNotFound() throws Exception {
        UnlockRequestCreateDto req = new UnlockRequestCreateDto();
        req.setEmail("nope@test.com");

        String json = mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();

        UnlockResponseDto resp = om.readValue(json, UnlockResponseDto.class);

        // then: nothing created, but response is generic
        assertThat(resp.getMessage()).isNotBlank();
        assertThat(unlockRequestRepository.findAll()).isEmpty();
    }

    @Test
    void create_shouldNotCreateRequest_whenUserExistsButNotLocked() throws Exception {
        User u = createUser("free@test.com", false);
        userRepository.save(u);

        UnlockRequestCreateDto req = new UnlockRequestCreateDto();
        req.setEmail("free@test.com");

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").exists());

        // then
        assertThat(unlockRequestRepository.findAll()).isEmpty();
    }

    @Test
    void create_shouldNotCreateDuplicateOpenRequest_whenOpenAlreadyExists() throws Exception {
        User u = createUser("dup@test.com", true);
        userRepository.save(u);

        // pre-existing OPEN request
        UnlockRequest r = new UnlockRequest();
        r.setUserId(u.getId());
        r.setEmail("dup@test.com");
        r.setStatus(ticketline.api.dto.unlock.UnlockRequestStatus.OPEN);
        r.setCreatedAt(OffsetDateTime.now().minusMinutes(5));
        unlockRequestRepository.save(r);

        UnlockRequestCreateDto req = new UnlockRequestCreateDto();
        req.setEmail("dup@test.com");

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").exists());

        // then: still only 1 OPEN request
        List<UnlockRequest> all = unlockRequestRepository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.getFirst().getStatus().name()).isEqualTo("OPEN");
    }
}
