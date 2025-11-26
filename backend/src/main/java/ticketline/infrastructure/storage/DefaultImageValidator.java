package ticketline.infrastructure.storage;

import org.springframework.stereotype.Component;

@Component
public class DefaultImageValidator implements ImageValidator {

    public static final long DEFAULT_MAX_SIZE_BYTES = 2L * 1024 * 1024;

    @Override
    public void validate(String contentType, long sizeBytes) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
