package integrationtest.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.domain.model.UnlockRequest;
import ticketline.domain.model.User;
import ticketline.domain.repository.UnlockRequestRepository;
import ticketline.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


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
class AdminUnlockRequestIntegrationTest {

    private static final String LIST_URL = "/api/admin/unlock-requests";
    private static final String BY_ID_URL = "/api/admin/unlock-requests/{id}";
    private static final String RESOLVE_URL = "/api/admin/unlock-requests/{id}/resolve";
    private static final String PASS = "StrongPass1!";
    private static final String hash = org.springframework.security.crypto.bcrypt.BCrypt
        .hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Autowired UserRepository userRepository;
    @Autowired UnlockRequestRepository unlockRequestRepository;


    @MockBean
    PasswordResetService passwordResetService;

    private User lockedUser;
    private UnlockRequest req1;
    private UnlockRequest req2;

    @BeforeEach
    void setUp() {
        unlockRequestRepository.deleteAll();

        User customer = new User();
        customer.setFirstName("User");
        customer.setLastName("Customer");
        customer.setEmail("user@test.com");
        customer.setPasswordHash(hash);
        customer.setRole("CUSTOMER");
        customer.setLocked(false);
        userRepository.save(customer);

        lockedUser = new User();
        lockedUser.setFirstName("Admin");
        lockedUser.setLastName("Target");
        lockedUser.setEmail("locked@test.com");
        lockedUser.setPasswordHash(hash);
        lockedUser.setRole("CUSTOMER");
        lockedUser.setLocked(true);
        lockedUser.setFailedAttempts(5);
        lockedUser.setLockReason("Too many failed login attempts");
        lockedUser.setLockTimestamp(OffsetDateTime.now().minusMinutes(3));
        lockedUser = userRepository.save(lockedUser);

        User lockedUser2 = new User();
        lockedUser2.setFirstName("Locked");
        lockedUser2.setLastName("Two");
        lockedUser2.setEmail("locked2@test.com");
        lockedUser2.setPasswordHash(hash);
        lockedUser2.setRole("CUSTOMER");
        lockedUser2.setLocked(true);
        lockedUser2.setFailedAttempts(5);
        lockedUser2.setLockReason("Too many failed login attempts");
        lockedUser2.setLockTimestamp(OffsetDateTime.now().minusMinutes(5));
        lockedUser2 = userRepository.save(lockedUser2);

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@google.com");
        admin.setPasswordHash(hash);
        admin.setRole("ADMIN");
        admin.setLocked(false);
        userRepository.save(admin);

        req1 = new UnlockRequest();
        req1.setUserId(lockedUser.getId());
        req1.setEmail(lockedUser.getEmail());
        req1.setStatus(UnlockRequestStatus.OPEN);
        req1.setCreatedAt(OffsetDateTime.now().minusMinutes(2));
        req1 = unlockRequestRepository.save(req1);

        req2 = new UnlockRequest();
        req2.setUserId(lockedUser2.getId());
        req2.setEmail(lockedUser2.getEmail());
        req2.setStatus(UnlockRequestStatus.OPEN);
        req2.setCreatedAt(OffsetDateTime.now().minusMinutes(1));
        req2 = unlockRequestRepository.save(req2);
    }
    private String authHeader(String email) throws Exception {
        String body = """
        {
          "email": "%s",
          "password": "%s"
        }
        """.formatted(email, AdminUnlockRequestIntegrationTest.PASS);

        String response = mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode json = om.readTree(response);
        return json.get("token").asText(); // already "Bearer ..."
    }

    private String adminAuthHeader() throws Exception {
        return authHeader("admin@google.com");
    }

    private String customerAuthHeader() throws Exception {
        return authHeader("user@test.com");
    }

    @Test
    void admin_list_shouldReturnAllIssues() throws Exception {
        mvc.perform(get(LIST_URL)
                .header(HttpHeaders.AUTHORIZATION, adminAuthHeader()))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].email").exists())
            .andExpect(jsonPath("$[1].email").exists());
    }

    @Test
    void admin_getById_shouldReturnCorrectIssue() throws Exception {
        mvc.perform(get(BY_ID_URL, req1.getId())
                .header(HttpHeaders.AUTHORIZATION, adminAuthHeader()))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(req1.getId()))
            .andExpect(jsonPath("$.email").value("locked@test.com"))
            .andExpect(jsonPath("$.status").value("OPEN"))
            .andExpect(jsonPath("$.userLockReason").value("Too many failed login attempts"))
            .andExpect(jsonPath("$.userLockTimestamp").exists());
    }

    @Test
    void admin_resolve_shouldResolveIssue_unlockUser_andTriggerReset() throws Exception {
        when(passwordResetService.requestReset(eq("locked@test.com"), eq(ResetInitiator.ADMIN)))
            .thenReturn(null);

        mvc.perform(post(RESOLVE_URL, req1.getId())
                .header(HttpHeaders.AUTHORIZATION, adminAuthHeader()))
            .andExpect(status().isOk());

        UnlockRequest updated = unlockRequestRepository.findById(req1.getId()).orElseThrow();
        assertThat(updated.getStatus().name()).isEqualTo("RESOLVED");
        assertThat(updated.getResolvedAt()).isNotNull();
        assertThat(updated.getResolvedBy()).isEqualTo("admin@google.com");

        User userUpdated = userRepository.findByEmailIgnoreCase("locked@test.com").orElseThrow();
        assertThat(userUpdated.isLocked()).isFalse();
        assertThat(userUpdated.getFailedAttempts()).isEqualTo(0);
        assertThat(userUpdated.getLockReason()).isNull();
        assertThat(userUpdated.getLockTimestamp()).isNull();

        verify(passwordResetService).requestReset("locked@test.com", ResetInitiator.ADMIN);
    }

    @Test
    void admin_endpoints_shouldRejectNonAdmin() throws Exception {
        mvc.perform(get(LIST_URL)
                .header(HttpHeaders.AUTHORIZATION, customerAuthHeader()))
            .andExpect(status().isForbidden());
    }
}
