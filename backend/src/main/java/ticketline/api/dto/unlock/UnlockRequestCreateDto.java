package ticketline.api.dto.unlock;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UnlockRequestCreateDto {
    @NotBlank
    @Email
    public String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
