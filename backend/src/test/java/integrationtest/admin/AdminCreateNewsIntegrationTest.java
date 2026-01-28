package integrationtest.admin;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import org.junit.jupiter.api.*;
import org.mockito.*;
import ticketline.domain.model.News;
import ticketline.domain.model.User;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
public class AdminCreateNewsIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    NewsRepository newsRepository;

    @Autowired
    UserRepository userRepository;

    @TempDir
    static Path tempMediaDir;

    private static final String PASS = "StrongPass1!";
    private static final String HASH = org.springframework.security.crypto.bcrypt.BCrypt
        .hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("storage.media.base-path", () -> tempMediaDir.toString());
    }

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

        JsonNode json = objectMapper.readTree(response);
        return json.get("token").asText();
    }

    @Test
    void createNews_shouldPersistNews_andStoreImage() throws Exception {
        // given
        CreateNewsRequestDto dto = new CreateNewsRequestDto(
            "Integration title",
            "Integration summary",
            "Integration full text"
        );

        MockMultipartFile dtoPart = new MockMultipartFile(
            "dto",
            "dto.json",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(dto)
        );

        byte[] imageBytes = "fake-png".getBytes();
        MockMultipartFile imagePart = new MockMultipartFile(
            "image",
            "news.png",
            "image/png",
            imageBytes
        );

        // when
        String responseBody =
            mvc.perform(
                    multipart("/api/admin/create-news")
                        .file(dtoPart)
                        .file(imagePart)
                        .header("Authorization", authHeader())
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode responseJson = objectMapper.readTree(responseBody);
        Long createdId = responseJson.get("id").asLong();

        // then: news persisted
        News saved = newsRepository.findById(createdId).orElseThrow();

        assertThat(saved.getTitle()).isEqualTo("Integration title");
        assertThat(saved.getSummary()).isEqualTo("Integration summary");
        assertThat(saved.getFullText()).isEqualTo("Integration full text");
        assertThat(saved.getImageUrl()).isNotBlank();

        // then: image stored
        Path storedImage = tempMediaDir.resolve(saved.getImageUrl());
        assertThat(Files.exists(storedImage)).isTrue();
        assertThat(Files.readAllBytes(storedImage)).isEqualTo(imageBytes);

        // then: image is publicly accessible
        mvc.perform(
                get("/media/" + saved.getImageUrl()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "image/png"))
            .andExpect(content().bytes(imageBytes));
    }

    @Test
    void createNews_returns4xx_whenImageTypeNotAllowed() throws Exception {
        CreateNewsRequestDto dto = new CreateNewsRequestDto("T", "S", "F");

        MockMultipartFile dtoPart = new MockMultipartFile(
            "dto",
            "dto.json",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(dto)
        );

        MockMultipartFile badImage = new MockMultipartFile(
            "image",
            "a.gif",
            "image/gif",
            "gif".getBytes()
        );

        mvc.perform(
                multipart("/api/admin/create-news")
                    .file(dtoPart)
                    .file(badImage)
                    .header("Authorization", authHeader())
            )
            .andExpect(status().is4xxClientError());
    }

    @Test
    void createNews_returns400_whenMissingImagePart() throws Exception {
        CreateNewsRequestDto dto = new CreateNewsRequestDto("T", "S", "F");

        MockMultipartFile dtoPart = new MockMultipartFile(
            "dto",
            "dto.json",
            MediaType.APPLICATION_JSON_VALUE,
            objectMapper.writeValueAsBytes(dto)
        );

        mvc.perform(
                multipart("/api/admin/create-news")
                    .file(dtoPart)
                    .header("Authorization", authHeader())
            )
            .andExpect(status().isBadRequest());
    }
}
