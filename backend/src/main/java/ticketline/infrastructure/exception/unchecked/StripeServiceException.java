package ticketline.infrastructure.exception.unchecked;

public class StripeServiceException extends RuntimeException {
    public StripeServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
