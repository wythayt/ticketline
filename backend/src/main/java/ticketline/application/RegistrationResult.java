package ticketline.application;

import java.util.List;

import ticketline.api.dto.registration.ValidationErrorDto;
import ticketline.domain.model.User;

public class RegistrationResult {
    private User user;
    private boolean created;
    private List<ValidationErrorDto> errors;

    public RegistrationResult() {
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isCreated() {
        return created;
    }

    public void setCreated(boolean created) {
        this.created = created;
    }

    public List<ValidationErrorDto> getErrors() {
        return errors;
    }

    public void setErrors(List<ValidationErrorDto> errors) {
        this.errors = errors;
    }
}
