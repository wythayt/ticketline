package integrationtest.admin;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.api.dto.admin.CreateUserRequestDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import org.junit.jupiter.api.*;
import org.mockito.*;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import static org.mockito.Mockito.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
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
public class AdminCreateUserIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @MockBean
    PasswordResetService passwordResetService;

    private static final String PASS = "StrongPass1!";
    private static final String hash = org.springframework.security.crypto.bcrypt.BCrypt
        .hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@google.com");
        admin.setPasswordHash(hash);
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
        """.formatted(email, AdminCreateUserIntegrationTest.PASS);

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


    @Test
    void createUser_shouldReturnSuccess() throws Exception {
        // given
        CreateUserRequestDto req = new CreateUserRequestDto();
        req.setFirstName("Max");
        req.setLastName("Mustermann");
        req.setEmail("max@example.com");
        req.setRole("ADMIN");

        // when
        mockMvc.perform(post("/api/admin/create-user")
                .header("Authorization", authHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.message").value("User created. Reset email sent."));

        // then: user persisted
        var savedOpt = userRepository.findByEmailIgnoreCase("max@example.com");
        assertThat(savedOpt).isPresent();

        var user = savedOpt.get();
        assertThat(user.isActivationPending()).isTrue();
        assertThat(user.getPasswordHash()).isNotBlank();

        // then: reset service called (but NOT executed)
        verify(passwordResetService, times(1))
            .requestReset("max@example.com", ResetInitiator.ADMIN);
    }

    @Test
    void createUser_duplicateEmail_returns409() throws Exception {
        // given: existing user in DB
        User u = new User();
        u.setFirstName("Existing");
        u.setLastName("User");
        u.setEmail("dup@example.com");
        u.setPasswordHash("someHash"); // satisfy @NotBlank
        u.setActivationPending(false);
        u.setLocked(false);
        userRepository.save(u);
        long afterInsert = userRepository.count();


        CreateUserRequestDto req = new CreateUserRequestDto();
        req.setFirstName("New");
        req.setLastName("Guy");
        req.setEmail("dup@example.com");
        req.setRole("USER");

        // when + then
        mockMvc.perform(post("/api/admin/create-user")
                .header("Authorization", authHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isConflict());

        // then: count did NOT change due to the failed request
        assertThat(userRepository.count()).isEqualTo(afterInsert);

        // then: still only one user with that email
        assertThat(userRepository.findAll().stream()
            .filter(x -> "dup@example.com".equalsIgnoreCase(x.getEmail()))
            .count()
        ).isEqualTo(1);

        // reset flow must NOT be triggered
        verify(passwordResetService, never()).requestReset(anyString(), any());
    }
}
