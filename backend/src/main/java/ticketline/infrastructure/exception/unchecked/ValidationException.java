package ticketline.infrastructure.exception.unchecked;

import java.util.List;
import ticketline.api.dto.registration.ValidationErrorDto;

public class ValidationException extends RuntimeException {
    private final List<ValidationErrorDto> errors;

    public ValidationException(List<ValidationErrorDto> errors) {
        super("Validation failed");
        this.errors = errors;
    }

    public List<ValidationErrorDto> getErrors() {
        return errors;
    }
}
