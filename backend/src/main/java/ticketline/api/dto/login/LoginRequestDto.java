package ticketline.api.dto.login;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.nio.CharBuffer;

public class LoginRequestDto {
    private String email;

    @Schema(writeOnly = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private char[] password;

    public LoginRequestDto() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public CharSequence getPassword() {
        return CharBuffer.wrap(password);
    }

    public void setPassword(char[] password) {
        this.password = password;
    }
}
