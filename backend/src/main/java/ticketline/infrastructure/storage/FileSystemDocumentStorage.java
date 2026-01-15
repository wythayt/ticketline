package ticketline.infrastructure.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Stores PDF documents on a Kubernetes PersistentVolume
 * mounted into the container's filesystem.
 *
 * This implementation uses a base directory (configurable via application.yml),
 * and stores PDFs using type-based subdirectories:
 *
 *   /data/documents/invoices/...
 *   /data/documents/cancellations/...
 *
 * Only the relative path is returned to the application layer.
 * The domain entities store only this relative path, never raw bytes.
 */
@Component
public class FileSystemDocumentStorage implements DocumentStorage {

    /**
     * Base directory for all stored PDFs.
     *
     * In production, this directory should be backed by a PersistentVolume.
     *
     * For local development the default is "/data/documents".
     *
     * Example Kubernetes Deployment:
     *   volumeMounts:
     *     - mountPath: /data/documents
     *       name: invoice-storage
     */
    @Value("${storage.documents.base-path:/data/documents}")
    private String basePath;

    @Override
    public String saveInvoicePdf(String invoiceNumber, byte[] pdfBytes) {
        String relativePath = "invoices/" + invoiceNumber + ".pdf";
        writeFile(relativePath, pdfBytes);
        return relativePath;
    }

    @Override
    public String saveCancellationInvoicePdf(String cancellationInvoiceNumber, byte[] pdfBytes) {
        String relativePath = "cancellations/" + cancellationInvoiceNumber + ".pdf";
        writeFile(relativePath, pdfBytes);
        return relativePath;
    }

    @Override
    public byte[] load(String relativePath) {
        try {
            Path filePath = Path.of(basePath, relativePath);
            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read stored PDF: " + relativePath, ex);
        }
    }

    /**
     * Writes the file into the PersistentVolume:
     *
     *   basePath + relativePath
     *
     * Ensures directories exist and overwrites any existing file.
     */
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
            throw new RuntimeException("Failed to store PDF: " + relativePath, ex);
        }
    }
}
