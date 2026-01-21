package integrationtest.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
public class AdminUserSearchIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockBean
    PasswordResetService passwordResetService;

    private static final String PASS = "StrongPass1!";
    private static final String HASH = org.springframework.security.crypto.bcrypt.BCrypt
        .hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@google.com");
        admin.setPasswordHash(HASH);
        admin.setRole("ADMIN");
        admin.setLocked(false);
        userRepository.save(admin);
    }

    private String authHeader() throws Exception {
        String email = "admin@google.com";
        String body = """
            {
              "email": "%s",
              "password": "%s"
            }
            """.formatted(email, PASS);

        String response = mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode json = om.readTree(response);
        return json.get("token").asText();
    }

    @Test
    void search_withFilters_returnsMatches() throws Exception {
        User match = new User();
        match.setFirstName("Alice");
        match.setLastName("Admin");
        match.setEmail("alice@example.com");
        match.setPasswordHash(HASH);
        match.setRole("ADMIN");
        match.setActivationPending(false);
        match.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(1));
        userRepository.save(match);

        User other = new User();
        other.setFirstName("Bob");
        other.setLastName("User");
        other.setEmail("bob@example.com");
        other.setPasswordHash(HASH);
        other.setRole("CUSTOMER");
        other.setActivationPending(false);
        other.setLastLoginAt(java.time.OffsetDateTime.now().minusDays(1));
        userRepository.save(other);

        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", authHeader())
                .param("emailLike", "alice")
                .param("role", "ADMIN")
                .param("status", "ACTIVE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].email").value("alice@example.com"))
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void search_withoutFilters_returnsEmpty() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", authHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void showAll_requiresPagination() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", authHeader())
                .param("showAll", "true"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void lock_selfRejected() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("admin@google.com").orElseThrow();

        mockMvc.perform(post("/api/admin/users/" + admin.getId() + "/lock")
                .header("Authorization", authHeader()))
            .andExpect(status().isBadRequest());
    }

    @Test
    void passwordReset_delegatesToService() throws Exception {
        User user = new User();
        user.setFirstName("Reset");
        user.setLastName("Target");
        user.setEmail("reset@example.com");
        user.setPasswordHash(HASH);
        user.setRole("CUSTOMER");
        userRepository.save(user);

        mockMvc.perform(post("/api/admin/users/" + user.getId() + "/password-reset")
                .header("Authorization", authHeader()))
            .andExpect(status().isOk());

        verify(passwordResetService, times(1))
            .requestReset("reset@example.com", ResetInitiator.ADMIN);
    }

    @Test
    void lock_invalidId_returns404() throws Exception {
        mockMvc.perform(post("/api/admin/users/99999/lock")
                .header("Authorization", authHeader()))
            .andExpect(status().isNotFound());
    }
}
