package integrationtest.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;
import ticketline.infrastructure.storage.FileSystemDocumentStorage;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration-style unit test for FileSystemDocumentStorage.
 *
 * This test verifies that the implementation:
 *  - writes PDF files to the filesystem
 *  - creates intermediate directories if needed
 *  - can read back the stored bytes
 *
 * No Spring context is required, and no actual PersistentVolume is needed.
 */
class FileSystemDocumentStorageTest {

    /**
     * JUnit provides a temporary directory for the duration of the test.
     * The directory is automatically deleted afterwards.
     */
    @TempDir
    Path tempDir;

    @Test
    void saveInvoicePdf_writesFile_and_loadReadsSameBytes() throws Exception {
        // given: a storage instance with its basePath overridden to a temp dir
        FileSystemDocumentStorage storage = new FileSystemDocumentStorage();
        ReflectionTestUtils.setField(storage, "basePath", tempDir.toString());

        byte[] pdfBytes = new byte[]{1, 2, 3, 4};
        String invoiceNumber = "INV-TEST-123";

        // when: saving the PDF
        String relativePath = storage.saveInvoicePdf(invoiceNumber, pdfBytes);

        // then: the file should physically exist under the temp directory
        Path expectedFile = tempDir.resolve(relativePath);
        assertTrue(Files.exists(expectedFile), "PDF file should exist on disk");

        // and: loading it should return the same bytes
        byte[] loaded = storage.load(relativePath);
        assertArrayEquals(pdfBytes, loaded, "Loaded bytes must match the original");
    }

    @Test
    void saveCancellationInvoicePdf_writesFile_and_loadReadsSameBytes() throws Exception {
        // given
        FileSystemDocumentStorage storage = new FileSystemDocumentStorage();
        ReflectionTestUtils.setField(storage, "basePath", tempDir.toString());

        byte[] pdfBytes = new byte[]{9, 9, 9};
        String cancellationNumber = "CIN-TEST-001";

        // when
        String relativePath = storage.saveCancellationInvoicePdf(cancellationNumber, pdfBytes);

        // then
        Path expectedFile = tempDir.resolve(relativePath);
        assertTrue(Files.exists(expectedFile), "Cancellation PDF file should exist on disk");

        byte[] loaded = storage.load(relativePath);
        assertArrayEquals(pdfBytes, loaded);
    }
}
