package unittests.image_storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ticketline.infrastructure.storage.ImageStorageImpl;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.*;

public class ImageStorageImplTest {

    @TempDir
    Path tempDir;

    private ImageStorageImpl storage;

    @BeforeEach
    void setUp() {
        storage = new ImageStorageImpl();
        setBasePath(storage, tempDir.toString());
    }

    @Test
    void saveNewsImage_throws_whenBytesNull() {
        assertThatThrownBy(() -> storage.saveNewsImage("a.png", null, "image/png"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Image is required");
    }

    @Test
    void saveNewsImage_throws_whenBytesEmpty() {
        assertThatThrownBy(() -> storage.saveNewsImage("a.png", new byte[0], "image/png"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Image is required");
    }

    @Test
    void saveNewsImage_throws_whenContentTypeNull() {
        assertThatThrownBy(() -> storage.saveNewsImage("a.png", new byte[]{1, 2}, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Only PNG and JPG images are allowed");
    }

    @Test
    void saveNewsImage_throws_whenContentTypeNotAllowed() {
        assertThatThrownBy(() -> storage.saveNewsImage("a.gif", new byte[]{1, 2}, "image/gif"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Only PNG and JPG images are allowed");
    }

    @Test
    void saveNewsImage_savesPng_andReturnsRelativePathWithPngExtension() throws IOException {
        byte[] bytes = "png-bytes".getBytes();

        String relativePath = storage.saveNewsImage("orig.png", bytes, "image/png");

        assertThat(relativePath).isNotBlank();
        assertThat(relativePath).endsWith(".png");

        // UUID + ".png"
        assertThat(relativePath).matches(uuidFileNameRegex("png"));

        Path savedPath = tempDir.resolve(relativePath);
        assertThat(Files.exists(savedPath)).isTrue();
        assertThat(Files.readAllBytes(savedPath)).isEqualTo(bytes);
    }

    @Test
    void saveNewsImage_savesJpg_andReturnsRelativePathWithJpgExtension() throws IOException {
        byte[] bytes = "jpg-bytes".getBytes();

        String relativePath = storage.saveNewsImage("orig.jpg", bytes, "image/jpeg");

        assertThat(relativePath).isNotBlank();
        assertThat(relativePath).endsWith(".jpg");
        assertThat(relativePath).matches(uuidFileNameRegex("jpg"));

        Path savedPath = tempDir.resolve(relativePath);
        assertThat(Files.exists(savedPath)).isTrue();
        assertThat(Files.readAllBytes(savedPath)).isEqualTo(bytes);
    }

    @Test
    void load_returnsBytes_whenFileExists() {
        byte[] bytes = "hello".getBytes();

        String relativePath = storage.saveNewsImage("x.png", bytes, "image/png");

        byte[] loaded = storage.load(relativePath);

        assertThat(loaded).isEqualTo(bytes);
    }

    @Test
    void load_throwsRuntimeException_whenFileMissing() {
        assertThatThrownBy(() -> storage.load("does-not-exist.png"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Failed to read stored image: does-not-exist.png");
    }

    private static void setBasePath(Object target, String basePath) {
        try {
            Field f = target.getClass().getDeclaredField("basePath");
            f.setAccessible(true);
            f.set(target, basePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set basePath in test", e);
        }
    }

    private static String uuidFileNameRegex(String ext) {
        // 8-4-4-4-12 hex + "." + ext
        return "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\." + Pattern.quote(ext) + "$";
    }

}
