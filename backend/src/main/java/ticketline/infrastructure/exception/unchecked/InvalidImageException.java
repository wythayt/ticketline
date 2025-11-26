package ticketline.infrastructure.exception.unchecked;

public class InvalidImageException extends RuntimeException {
    public InvalidImageException(String reason) {
        super(reason);
    }
}
