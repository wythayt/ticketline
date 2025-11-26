package ticketline.infrastructure.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorage {
    String storeProfileImage(MultipartFile file, String keyHint);

    void delete(String path);
}
