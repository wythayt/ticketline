package ticketline.infrastructure.exception.unchecked;

public class ProfileEmailAlreadyUsedException extends RuntimeException {
    private final String field;

    public ProfileEmailAlreadyUsedException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
