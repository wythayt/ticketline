package integrationtest.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.auth.ForgotPasswordRequestDto;
import ticketline.api.dto.auth.ResetPasswordRequestDto;
import ticketline.application.email.EmailAttachment;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UserRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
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

    // Security properties
    "security.auth.header=Authorization",
    "security.auth.prefix=Bearer ",
    "security.auth.login-uri=/api/login",
    "security.jwt.secret=a-very-very-very-very-long-64byte-secret-for-tests-xxxxxxxxxxxxxxxxxxxxxxxxxxxx",
    "security.jwt.type=JWT",
    "security.jwt.issuer=ticketline",
    "security.jwt.audience=test",
    "security.jwt.expiration-time=900000"
})
@Transactional
class ForgotPasswordIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordResetTokenRepository tokenRepository;

    @Autowired
    InMemoryEmailServiceStub emailStub;

    private static final String GENERIC_MESSAGE =
        "If an account exists for this email, a reset link was sent.";

    // exact TTL doesn't matter, should be valid
    private static final Duration MIN_EXPECTED_TTL = Duration.ofMinutes(5);
    private static final Duration MAX_EXPECTED_TTL = Duration.ofMinutes(61);

    @BeforeEach
    void setUp() {
        // no users, no tokens, empty mailbox
        emailStub.reset();
        tokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void existingUnlockedUser_createsToken_persistsIt_and_sendsResetEmail() throws Exception {
        // Given: an existing unlocked user in the database.
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("user@example.com");
        user.setPasswordHash("hashed-password");
        user.setLocked(false);
        userRepository.save(user);

        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail(user.getEmail());

        String json = objectMapper.writeValueAsString(dto);

        // When: the frontend calls POST /api/forgot-password with this email.
        mockMvc.perform(post("/api/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            // From the outside, we always return the same generic message.
            .andExpect(jsonPath("$.message").value(GENERIC_MESSAGE));

        // Then: there should be exactly one token row in the database.
        List<PasswordResetToken> tokens = tokenRepository.findAll();
        assertThat(tokens).hasSize(1);

        PasswordResetToken token = tokens.get(0);

        // The token belongs to our user
        assertThat(token.getUser().getEmail()).isEqualTo(user.getEmail());
        // has a non-empty token string
        assertThat(token.getToken()).isNotBlank();
        // and is still unused at this point.
        assertThat(token.isUsed()).isFalse();

        // Check TTL is ok
        Instant now = Instant.now();
        assertThat(token.getExpiresAt()).isAfter(now.plus(MIN_EXPECTED_TTL).minusSeconds(60));
        assertThat(token.getExpiresAt()).isBefore(now.plus(MAX_EXPECTED_TTL));

        // Should send exactly one password-reset email,
        // addressed to this user and containing the same token
        assertThat(emailStub.passwordResetMails).hasSize(1);
        InMemoryEmailServiceStub.PasswordResetMail mail = emailStub.passwordResetMails.get(0);

        assertThat(mail.user().getEmail()).isEqualTo(user.getEmail());
        assertThat(mail.token().getId()).isEqualTo(token.getId());

        // when full link renders
        // TODO assertThat(mail.plainTextBody()).contains(token.getToken());
    }

    @Test
    void existingLockedUser_doesNotCreateToken_but_canTriggerLockedAccountEmail() throws Exception {
        // Given: an existing user that is locked.
        User lockedUser = new User();
        lockedUser.setFirstName("Locked");
        lockedUser.setLastName("User");
        lockedUser.setEmail("locked@example.com");
        lockedUser.setPasswordHash("hashed");
        lockedUser.setLocked(true);
        userRepository.save(lockedUser);

        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail(lockedUser.getEmail());
        String json = objectMapper.writeValueAsString(dto);

        // When: they try to use the forgot-password form.
        mockMvc.perform(post("/api/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value(GENERIC_MESSAGE));

        // Then: no token is created, because the account is locked.
        assertThat(tokenRepository.findAll()).isEmpty();

        // And no reset mail is sent
        assertThat(emailStub.passwordResetMails).isEmpty();

        // send a special locked-account mail
        assertThat(emailStub.lockedAccountMails)
            .hasSize(1);
        assertThat(emailStub.lockedAccountMails.getFirst().getEmail())
            .isEqualTo(lockedUser.getEmail());
    }

    @Test
    void nonexistentUser_createsNoToken_and_sendsNoEmail_but_responseIsStillGeneric() throws Exception {
        // Given: an email that does NOT exist in the database.
        String email = "missing@example.com";

        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail(email);
        String json = objectMapper.writeValueAsString(dto);

        // When: someone types this email on the forgot-password page.
        mockMvc.perform(post("/api/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value(GENERIC_MESSAGE));

        // Then: no user, no token, no mails
        assertThat(userRepository.findByEmailIgnoreCase(email)).isEmpty();
        assertThat(tokenRepository.findAll()).isEmpty();
        assertThat(emailStub.passwordResetMails).isEmpty();
        assertThat(emailStub.lockedAccountMails).isEmpty();
    }

    @Test
    void forgotThenResetPassword_tokenRespectsTtl_and_isSingleUse() throws Exception {
        // Given: an existing unlocked user.
        User user = new User();
        user.setFirstName("Ttl");
        user.setLastName("User");
        user.setEmail("ttl@example.com");
        user.setPasswordHash("old-hash");
        user.setLocked(false);
        userRepository.save(user);

        // Step 1: user requests reset via forgot-password.
        ForgotPasswordRequestDto forgotDto = new ForgotPasswordRequestDto();
        forgotDto.setEmail(user.getEmail());
        String forgotJson = objectMapper.writeValueAsString(forgotDto);

        mockMvc.perform(post("/api/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(forgotJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value(GENERIC_MESSAGE));

        // We reload token from DB; there should be exactly one.
        List<PasswordResetToken> tokens = tokenRepository.findAll();
        assertThat(tokens).hasSize(1);
        PasswordResetToken token = tokens.get(0);

        // check on TTL.
        Instant now = Instant.now();
        assertThat(token.getExpiresAt()).isAfter(now);
        assertThat(token.getExpiresAt()).isBefore(now.plus(MAX_EXPECTED_TTL));

        // Step 2: simulate following the email link and posting new password.
        ResetPasswordRequestDto resetDto = new ResetPasswordRequestDto();
        resetDto.setToken(token.getToken());
        resetDto.setNewPassword("Aa1@strong");
        resetDto.setConfirmPassword("Aa1@strong");

        String resetJson = objectMapper.writeValueAsString(resetDto);

        mockMvc.perform(post("/api/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(resetJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Password has been reset."));

        // After reset, the token must be marked as used.
        Optional<PasswordResetToken> reloadedToken =
            tokenRepository.findById(token.getId());
        assertThat(reloadedToken).isPresent();
        assertThat(reloadedToken.get().isUsed()).isTrue();

        // And the user’s password hash should be updated in the DB.
        User reloadedUser =
            userRepository.findByEmailIgnoreCase(user.getEmail()).orElseThrow();
        assertThat(reloadedUser.getPasswordHash())
            .isNotBlank()
            .isNotEqualTo("old-hash");

        // Step 3: trying to reuse the same token again should fail with a 4xx.
        mockMvc.perform(post("/api/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(resetJson))
            .andExpect(status().is4xxClientError());
    }

    @TestConfiguration
    static class EmailStubConfig {

        @Bean
        @Primary
        InMemoryEmailServiceStub inMemoryEmailServiceStub() {
            return new InMemoryEmailServiceStub();
        }

        @Bean
        @Primary
        EmailService emailService(InMemoryEmailServiceStub stub) {
            return stub;
        }
    }

    static class InMemoryEmailServiceStub implements EmailService {
        record PasswordResetMail(User user, PasswordResetToken token, String plainTextBody) {
        }

        final List<PasswordResetMail> passwordResetMails = new ArrayList<>();
        final List<User> lockedAccountMails = new ArrayList<>();

        @Override
        public void sendEmail(
            String to,
            String subject,
            String text,
            List<EmailAttachment> attachments
        ) {
        }

        @Override
        public void sendPasswordResetMail(User user, PasswordResetToken token) {
            String body = "Password reset token: " + token.getToken();
            passwordResetMails.add(new PasswordResetMail(user, token, body));
        }

        @Override
        public void sendLockedAccountMail(User user) {
            lockedAccountMails.add(user);
        }

        void reset() {
            passwordResetMails.clear();
            lockedAccountMails.clear();
        }
    }
}
