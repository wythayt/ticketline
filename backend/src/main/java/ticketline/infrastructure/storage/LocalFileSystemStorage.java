package ticketline.infrastructure.storage;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class LocalFileSystemStorage implements FileStorage {

    @Override
    public String storeProfileImage(MultipartFile file, String keyHint) {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public void delete(String path) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
