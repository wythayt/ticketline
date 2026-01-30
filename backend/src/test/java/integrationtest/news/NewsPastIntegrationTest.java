package integrationtest.news;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ticketline.BackendApplication;
import ticketline.domain.model.News;
import ticketline.domain.model.NewsUserStatus;
import ticketline.domain.model.User;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.NewsUserStatusRepository;
import ticketline.domain.repository.UserRepository;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    "stripe.secret-key=test-secret-key",
    "stripe.publishable-key=test-publishable-key",
    "security.auth.header=Authorization",
    "security.auth.prefix=Bearer "
})
class NewsPastIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    NewsRepository newsRepository;

    @Autowired
    NewsUserStatusRepository statusRepository;

    private String userToken;
    private String otherToken;

    private Long readNews1Id;
    private Long readNews2Id;
    private Long unreadNewsId;

    @BeforeEach
    void setup() {
        statusRepository.deleteAll();
        newsRepository.deleteAll();
        // we intentionally do not clear users to avoid issues with FK constraints

        // create test users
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
        other.setEmail("alice@example.com");
        other.setFirstName("Alice");
        other.setLastName("Tester");
        other.setRole("CUSTOMER");
        other.setPasswordHash(hash);
        users.save(other);

        this.userToken = buildJwt("john@example.com", List.of("CUSTOMER"));
        this.otherToken = buildJwt("alice@example.com", List.of("CUSTOMER"));

        // create news entries
        readNews1Id = newsRepository.save(buildNews(
            "Read 1", "https://img/1.png", "Summary 1"
        )).getId();

        readNews2Id = newsRepository.save(buildNews(
            "Read 2", "https://img/2.png", "Summary 2"
        )).getId();

        unreadNewsId = newsRepository.save(buildNews(
            "Unread", "https://img/3.png", "Summary 3"
        )).getId();

        // mark two as read for john@example.com
        statusRepository.save(new NewsUserStatus(readNews1Id, "john@example.com", OffsetDateTime.now()));
        statusRepository.save(new NewsUserStatus(readNews2Id, "john@example.com", OffsetDateTime.now()));

        // mark only one as read for alice@example.com, to check user scoping
        statusRepository.save(new NewsUserStatus(readNews1Id, "alice@example.com", OffsetDateTime.now()));
    }

    private News buildNews(String title, String imageUrl, String summary) {
        try {
            News n = News.class.getDeclaredConstructor().newInstance();
            setField(n, "title", title);
            setField(n, "imageUrl", imageUrl);
            setField(n, "publicationDate", OffsetDateTime.parse("2025-01-01T10:00:00Z"));
            setField(n, "summary", summary);
            setField(n, "fullText", summary + " full text");
            return n;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to build News entity for tests", e);
        }
    }

    private void setField(Object target, String fieldName, Object value) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private String buildJwt(String email, List<String> roles) {
        byte[] keyBytes =
            "a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx"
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
    @DisplayName("GET /api/news/past returns only read news for current user")
    void getPast_returnsReadNewsForCurrentUser() throws Exception {
        mvc.perform(get("/api/news/past")
                .header("Authorization", userToken)
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            // John has two read news entries -> they are inside the 'content' array
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].id").isNumber())
            .andExpect(jsonPath("$.content[0].title").isString())
            .andExpect(jsonPath("$.content[0].imageUrl").isString())
            .andExpect(jsonPath("$.content[0].summary").isString())
            .andExpect(jsonPath("$.content[0].read").value(true));

        // sanity check: Alice has only one read news entry
        mvc.perform(get("/api/news/past")
                .header("Authorization", otherToken)
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/news/past supports basic pagination")
    void getPast_supportsPagination() throws Exception {
        // page 0, size 1 -> first item
        mvc.perform(get("/api/news/past")
                .header("Authorization", userToken)
                .param("page", "0")
                .param("size", "1")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.number").value(0));

        // page 1, size 1 -> second item
        mvc.perform(get("/api/news/past")
                .header("Authorization", userToken)
                .param("page", "1")
                .param("size", "1")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.number").value(1));

        // page too large -> empty content array
        mvc.perform(get("/api/news/past")
                .header("Authorization", userToken)
                .param("page", "10")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/news/past requires JWT")
    void getPast_requiresJwt() throws Exception {
        mvc.perform(get("/api/news/past"))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/news is public and returns all news entries as a Page")
    void getPublicNews_isPublicAndReturnsAllNews() throws Exception {
        mvc.perform(get("/api/news")
                .param("page", "0")
                .param("size", "50")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            // public list does not care about read status, should return all 3 news in 'content'
            .andExpect(jsonPath("$.content.length()").value(3))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.number").value(0));
    }
}
