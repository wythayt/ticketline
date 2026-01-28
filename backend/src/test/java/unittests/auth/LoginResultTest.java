package unittests.auth;

import org.junit.jupiter.api.Test;
import ticketline.application.auth.login.LoginResult;
import ticketline.api.dto.login.LoginResponseDto;
import ticketline.domain.model.User;

import static org.assertj.core.api.Assertions.*;

public class LoginResultTest {

    @Test
    void success_containsTokenEmailRoles_andMapsToDto() {
        User u = new User();
        u.setFirstName("Max");
        u.setLastName("Mustermann");
        u.setEmail("max@example.com");
        u.setRole("CUSTOMER");

        LoginResult r = LoginResult.success("Bearer T", u);

        assertThat(r.isSuccess()).isTrue();
        assertThat(r.getEmail()).isEqualTo("max@example.com");
        assertThat(r.getRoles()).containsExactly("CUSTOMER");
        assertThat(r.getToken()).isEqualTo("Bearer T");

        LoginResponseDto dto = r.toResponseDto();
        assertThat(dto).isNotNull();
        assertThat(dto.getEmail()).isEqualTo("max@example.com");
        assertThat(dto.getFirstName()).isEqualTo("Max");
        assertThat(dto.getLastName()).isEqualTo("Mustermann");
    }

    @Test
    void failure_hasReason_andNoDto() {
        LoginResult r = LoginResult.failure("Invalid credentials");
        assertThat(r.isSuccess()).isFalse();
        assertThat(r.getReason()).contains("Invalid");
        assertThat(r.toResponseDto()).isNull();
    }

    @Test
    void locked_flagTrue_andNoDto() {
        LoginResult r = LoginResult.locked("Too many attempts");
        assertThat(r.isSuccess()).isFalse();
        assertThat(r.isLocked()).isTrue();
        assertThat(r.getReason()).contains("Too many");
        assertThat(r.toResponseDto()).isNull();
    }
}