package integrationtest.news;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import ticketline.domain.model.User;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.NewsUserStatusRepository;
import ticketline.domain.repository.UserRepository;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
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
class NewsReadFlowIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    NewsRepository newsRepository;

    @Autowired
    NewsUserStatusRepository statusRepository;

    @Autowired
    ObjectMapper om;

    private String userToken;
    private Long newsId;

    @BeforeEach
    void setup() {
        statusRepository.deleteAll();
        newsRepository.deleteAll();
        // do not delete users to avoid FK issues from other tests

        // create a test user
        var hash = org.springframework.security.crypto.bcrypt.BCrypt
            .hashpw("CorrectPass1!", org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

        var user = new User();
        user.setEmail("john@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole("CUSTOMER");
        user.setPasswordHash(hash);
        users.save(user);

        this.userToken = buildJwt("john@example.com", List.of("CUSTOMER"));

        // create a single news entry (initially unread for this user)
        News saved = newsRepository.save(buildNews(
            "Hello world", "https://img/1.png", "Summary"
        ));
        newsId = saved.getId();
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
    @DisplayName("Reading news moves it from /current to /past for the same user")
    void readNews_movesFromCurrentToPast() throws Exception {
        // 1) Initially the news is unread -> appears in /api/news/current (Page)
        String currentResponse = mvc.perform(get("/api/news/current")
                .header("Authorization", userToken)
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.number").value(0))
            .andExpect(jsonPath("$.size").value(10))
            .andReturn()
            .getResponse()
            .getContentAsString();

        JsonNode currentJson = om.readTree(currentResponse);
        JsonNode currentContent = currentJson.get("content");
        assertThat(currentContent).isNotNull();
        assertThat(currentContent).hasSize(1);
        assertThat(currentContent.get(0).get("id").asLong()).isEqualTo(newsId);

        // 2) Open detail -> should mark news as read
        mvc.perform(get("/api/news/{id}", newsId)
                .header("Authorization", userToken)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(newsId))
            .andExpect(jsonPath("$.read").value(true));

        // 3) Now /api/news/current should be empty for this user (empty page)
        mvc.perform(get("/api/news/current")
                .header("Authorization", userToken)
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0))
            .andExpect(jsonPath("$.totalElements").value(0));

        // 4) And /api/news/past should contain the news (Page with one element in content)
        mvc.perform(get("/api/news/past")
                .header("Authorization", userToken)
                .param("page", "0")
                .param("size", "10")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].id").value(newsId))
            .andExpect(jsonPath("$.content[0].read").value(true))
            .andExpect(jsonPath("$.totalElements").value(1));
    }
}
