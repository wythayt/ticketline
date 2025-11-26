package ticketline.api.dto.registration;

public class ValidationErrorDto {
    private String field;
    private String message;

    public ValidationErrorDto() {
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
