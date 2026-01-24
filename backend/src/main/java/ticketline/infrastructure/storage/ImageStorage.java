package ticketline.infrastructure.storage;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorage {

    String saveNewsImage(String originalFilename, byte[] bytes, String contentType);

    byte[] load(String relativePath);
}
