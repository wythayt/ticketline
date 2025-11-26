package ticketline.infrastructure.storage;

public interface ImageValidator {
    void validate(String contentType, long sizeBytes);
}
