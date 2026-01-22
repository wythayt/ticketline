package ticketline.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ticketline.application.auth.login.UserLoginServiceImpl;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Set;
import java.util.UUID;

@Component
public class ImageStorageImpl implements ImageStorage {

    private static final Logger LOG = LoggerFactory.getLogger(ImageStorageImpl.class);

    private static final Path MEDIA_DIR =
        Paths.get("src/main/resources/static/media");

    @Value("${storage.media.base-path:/data/media}")
    private String basePath;

    private static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg");

    @Override
    public String saveNewsImage(String originalFilename, byte[] bytes, String contentType) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Image is required");
        }
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only PNG and JPG images are allowed");
        }

        String ext = contentType.equals("image/png") ? "png" : "jpg";
        String filename = UUID.randomUUID() + "." + ext;

        String relativePath = filename;
        writeFile(relativePath, bytes);

        return relativePath;
    }

    @Override
    public byte[] load(String relativePath) {
        try {
            Path filePath = Path.of(basePath, relativePath);
            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read stored image: " + relativePath, ex);
        }
    }

    private void writeFile(String relativePath, byte[] bytes) {
        try {
            Path directory = Path.of(basePath, relativePath).getParent();
            if (directory != null) {
                Files.createDirectories(directory);
            }

            Path filePath = Path.of(basePath, relativePath);

            Files.write(
                filePath,
                bytes,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
            );

        } catch (IOException ex) {
            throw new RuntimeException("Failed to store image: " + relativePath, ex);
        }
    }
}
