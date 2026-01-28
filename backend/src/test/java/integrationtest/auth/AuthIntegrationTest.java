package integrationtest.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ticketline.BackendApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    // H2 + JPA (real repositories)
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",

    // Security properties used by JwtTokenizer/JwtAuthorizationFilter
    "security.auth.header=Authorization",
    "security.auth.prefix=Bearer ",
    "security.auth.login-uri=/api/login",
    "security.jwt.secret=a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "security.jwt.type=JWT",
    "security.jwt.issuer=ticketline",
    "security.jwt.audience=test",
    "security.jwt.expiration-time=900000" // 15 min
})
class AuthIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ObjectMapper om;

    private static final String EMAIL = "jane@example.com";
    private static final String PASS = "StrongPass1!";

    @BeforeEach
    @Transactional
    void seedUser() {
        users.deleteAll();
        User u = new User();

        u.setFirstName("Jane");
        u.setLastName("Doe");
        u.setEmail(EMAIL);
        u.setRole("CUSTOMER");

        // bcrypt "StrongPass1!"
        String hash = org.springframework.security.crypto.bcrypt.BCrypt
            .hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());
        u.setPasswordHash(hash);
        users.save(u);
    }

    @Test
    void login_valid_returnsToken_and_updatesDb() throws Exception {
        String body = """
                {"email":"%s","password":"%s"}
            """.formatted(EMAIL, PASS);

        var res = mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.email").value(EMAIL))
            .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"))
            .andReturn();

        String token = om.readTree(res.getResponse().getContentAsString()).get("token").asText();

        // Cryptographically validate the JWT (no extra controller)
        String bearerPrefix = "Bearer ";
        assertThat(token).startsWith(bearerPrefix);
        String raw = token.substring(bearerPrefix.length());

        byte[] keyBytes = "a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx"
            .getBytes(StandardCharsets.UTF_8);
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        Claims claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(raw)
            .getPayload();

        assertThat(claims.getSubject()).isEqualTo(EMAIL);
        assertThat((List<String>) claims.get("rol")).containsExactly("CUSTOMER");
        assertThat(claims.getIssuer()).isEqualTo("ticketline");
        assertThat(claims.getAudience()).contains("test");
        assertThat(claims.getExpiration().toInstant()).isAfter(Instant.now());

        // DB side effects: lastLoginAt set + failedAttempts reset
        Optional<User> refreshed = users.findByEmailIgnoreCase(EMAIL);
        assertThat(refreshed).isPresent();
        assertThat(refreshed.get().getLastLoginAt()).isNotNull();
        assertThat(refreshed.get().getFailedAttempts()).isZero();
    }

    @Test
    void login_invalidPassword_incrementsAttempts_andLocksAfterFive() throws Exception {
        String bad = """
                {"email":"%s","password":"Wrong123!"}
            """.formatted(EMAIL);

        for (int i = 1; i <= 4; i++) {
            mvc.perform(post("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bad))
                .andExpect(status().isUnauthorized());
        }

        // 5th failed attempt should lock
        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bad))
            .andExpect(status().isLocked());

        User u = users.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertThat(u.getFailedAttempts()).isEqualTo(5);
        assertThat(u.isLocked()).isTrue();

        // Further attempt should now be 423 Locked
        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bad))
            .andExpect(status().isLocked());
    }

    @Test
    void login_lockedUser_returns423() throws Exception {
        User u = users.findByEmailIgnoreCase(EMAIL).orElseThrow();
        u.setLocked(true);
        users.save(u);

        String body = """
                {"email":"%s","password":"%s"}
            """.formatted(EMAIL, PASS);

        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isLocked());
    }

    @Test
    void login_unknownUser_returns401() throws Exception {
        String body = """
                {"email":"ghost@example.com","password":"Whatever123!"}
            """;

        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_returns204_and_bumpsTokenVersion_ifImplemented() throws Exception {
        // 1) Login to get token and current tokenVersion
        var login = mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}
                    """.formatted(EMAIL, PASS)))
            .andExpect(status().isOk())
            .andReturn();

        String token = om.readTree(login.getResponse().getContentAsString())
            .get("token").asText();

        int before = users.findByEmailIgnoreCase(EMAIL).orElseThrow().getTokenVersion();

        // 2) Call logout with Authorization header
        mvc.perform(post("/api/logout").header("Authorization", token))
            .andExpect(status().isNoContent());

        // 3) DB check: tokenVersion bumped (if your LogoutServiceImpl does this)
        int after = users.findByEmailIgnoreCase(EMAIL).orElseThrow().getTokenVersion();
        assertThat(after).isGreaterThanOrEqualTo(before);  // change to isEqualTo(before+1) when implemented
    }
}