package integrationtest.registration;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.api.dto.registration.RegistrationRequestDto;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.crypto.bcrypt.BCrypt.checkpw;
import static org.springframework.security.crypto.bcrypt.BCrypt.hashpw;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    "spring.jpa.show-sql=false",
})
public class RegistrationIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ObjectMapper om;

    private static final String EMAIL = "jane@example.com";
    private static final String PASS = "StrongPass1!";

    @BeforeEach
    void setup() {
        users.deleteAll();
    }

    private RegistrationRequestDto createDto(
        String firstName, String lastName, String email, String password
    ) {
        RegistrationRequestDto dto = new RegistrationRequestDto();
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }


    @Test
    void register_success() throws Exception {
        var dto = createDto("Jane", "Doe", EMAIL, PASS);

        mvc.perform(
            post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(dto))
        ).andExpect(status().isCreated());

        assertTrue(users.findByEmailIgnoreCase("jane@example.com").isPresent());
        var createdUser = users.findByEmailIgnoreCase(EMAIL).orElseThrow();

        assertNotEquals(PASS, createdUser.getPasswordHash());

        assertTrue(
            checkpw(
                PASS,
                createdUser.getPasswordHash()
            )
        );
    }


    @Test
    void register_existingEmail_returnsConflict() throws Exception {

        User existing = new User();
        String hash = hashpw(PASS, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());
        existing.setFirstName("Existing");
        existing.setLastName("User");
        existing.setEmail(EMAIL);
        existing.setPasswordHash(hash);
        users.save(existing);

        var dto = createDto("Jane", "Smith", EMAIL, PASS);

        mvc.perform(
            post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(dto))
        ).andExpect(status().isConflict());
    }


    @Test
    void register_invalidPassword_returnsBadRequest() throws Exception {
        var dto = createDto("Test", "User", EMAIL, "123");

        mvc.perform(
            post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(dto))
        ).andExpect(status().isUnprocessableEntity());
    }


    @Test
    void register_invalidEmail_returnsBadRequest() throws Exception {
        var dto = createDto("Anna", "Klein", "not-an-email", PASS);

        mvc.perform(
            post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(dto))
        ).andExpect(status().isUnprocessableEntity());
    }
}
