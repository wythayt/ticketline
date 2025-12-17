package integrationtest.account;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.BackendApplication;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",

    "security.jwt.secret=a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "security.jwt.issuer=ticketline",
    "security.jwt.audience=test",
    "security.jwt.expiration-time=900000",
})
class AccountIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ObjectMapper om;

    private String userToken;

    @BeforeEach
    void setup() {
        users.deleteAll();

        var hash = org.springframework.security.crypto.bcrypt.BCrypt
            .hashpw("CorrectPass1!", org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

        var user = new User();
        user.setEmail("john@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole("CUSTOMER");
        user.setPasswordHash(hash);
        users.save(user);

        var other = new User();
        other.setEmail("taken@example.com");
        other.setFirstName("Alice");
        other.setLastName("Tester");
        other.setRole("CUSTOMER");
        other.setPasswordHash(hash);
        users.save(other);

        this.userToken = buildJwt("john@example.com", List.of("CUSTOMER"));
    }

    private String buildJwt(String email, List<String> roles) {
        byte[] keyBytes = "a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx"
            .getBytes(StandardCharsets.UTF_8);
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        return "Bearer " + Jwts.builder()
            .issuer("ticketline")
            .audience().add("test").and()
            .subject(email)
            .claim("rol", roles)
            .expiration(java.util.Date.from(Instant.now().plusSeconds(600)))
            .signWith(key, Jwts.SIG.HS512)
            .compact();
    }

    @Test
    @DisplayName("GET /api/account returns profile; payments ignored for now")
    void getAccount_profileOnlyAssertions() throws Exception {
        mvc.perform(get("/api/account")
                .header("Authorization", userToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.profile.email").value("john@example.com"))
            .andExpect(jsonPath("$.profile.firstName").value("John"))
            .andExpect(jsonPath("$.profile.lastName").value("Doe"));
        // TODO(payments): later assert structure and contents:
        // .andExpect(jsonPath("$.paymentMethods").isArray())
        // .andExpect(jsonPath("$.paymentMethods.length()").value(0 or >0))
        // .andExpect(jsonPath("$.paymentMethods[0].brand").value("visa"))
    }

    @Nested
    class UpdateProfile {

        @Test
        @DisplayName("PUT /api/account/edit updates first, last, email")
        void updateProfile_success() throws Exception {
            var dto = new ProfileUpdateRequestDto("Johnny", "Updated", "johnny@example.com");

            mvc.perform(put("/api/account/edit")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("johnny@example.com"))
                .andExpect(jsonPath("$.firstName").value("Johnny"));

            var updated = users.findByEmailIgnoreCase("johnny@example.com").orElseThrow();
            assertThat(updated.getFirstName()).isEqualTo("Johnny");
        }

        @Test
        @DisplayName("PUT /api/account/edit fails if email already taken")
        void updateProfile_emailConflict() throws Exception {
            var dto = new ProfileUpdateRequestDto("John", "Doe", "taken@example.com");

            mvc.perform(put("/api/account/edit")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isConflict());
        }
    }

    @Nested
    class ChangePasswordTests {

        @Test
        @DisplayName("POST /api/account/edit changes password")
        void changePassword_success() throws Exception {
            var dto = new PasswordChangeRequestDto("CorrectPass1!", "NewStrong1!");

            mvc.perform(post("/api/account/edit")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

            var refreshed = users.findByEmailIgnoreCase("john@example.com").orElseThrow();
            assertThat(refreshed.getPasswordHash()).doesNotContain("CorrectPass1!");
        }

        @Test
        @DisplayName("POST /api/account/edit fails when current password wrong")
        void changePassword_wrongCurrentPassword() throws Exception {
            var dto = new PasswordChangeRequestDto("WRONG", "NewStrong1!");

            mvc.perform(post("/api/account/edit")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("POST /api/account/edit fails for invalid new password")
        void changePassword_invalidNewPassword() throws Exception {
            var dto = new PasswordChangeRequestDto("CorrectPass1!", "123");

            mvc.perform(post("/api/account/edit")
                    .header("Authorization", userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class SecurityTests {

        @Test
        @DisplayName("GET /api/account requires JWT")
        void getRequiresJwt() throws Exception {
            mvc.perform(get("/api/account"))
                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PUT /api/account/edit requires JWT")
        void putRequiresJwt() throws Exception {
            mvc.perform(put("/api/account/edit"))
                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /api/account/edit requires JWT")
        void postRequiresJwt() throws Exception {
            mvc.perform(post("/api/account/edit"))
                .andExpect(status().isForbidden());
        }
    }

    @Nested
    class DeleteAccountTests {

        @Test
        @DisplayName("DELETE /api/account deletes current user and returns 204")
        void deleteAccount_success() throws Exception {
            // user exists before deletion
            assertThat(users.findByEmailIgnoreCase("john@example.com")).isPresent();

            mvc.perform(delete("/api/account")
                    .header("Authorization", userToken))
                .andExpect(status().isNoContent());

            // user is gone after deletion
            assertThat(users.findByEmailIgnoreCase("john@example.com")).isNotPresent();
        }

        @Test
        @DisplayName("DELETE /api/account is idempotent — calling twice is still 204")
        void deleteAccount_idempotent() throws Exception {
            mvc.perform(delete("/api/account")
                    .header("Authorization", userToken))
                .andExpect(status().isNoContent());

            // second deletion should NOT 404
            mvc.perform(delete("/api/account")
                    .header("Authorization", userToken))
                .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("DELETE /api/account requires JWT")
        void deleteRequiresJwt() throws Exception {
            mvc.perform(delete("/api/account"))
                .andExpect(status().isForbidden());
        }
    }

}
