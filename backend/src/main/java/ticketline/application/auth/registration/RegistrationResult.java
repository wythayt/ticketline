package ticketline.application.auth.registration;

import ticketline.domain.model.User;

public class RegistrationResult {
    private User user;
    private boolean created;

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
}
