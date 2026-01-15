package ticketline.infrastructure.storage;

/**
 * Abstraction for persistent PDF document storage.
 *
 * The storage implementation is responsible for physically storing
 * the generated PDF files (e.g., on a Kubernetes PersistentVolume),
 * and returning a relative path that can be persisted with the domain
 * entities (Invoice, CancellationInvoice, Ticket, etc).
 *
 * The relative path must remain stable so documents can be fetched later.
 */
public interface DocumentStorage {

    /**
     * Stores a generated invoice PDF and returns a relative path
     * that can be used to locate it later.
     *
     * Example returned path:
     *   "invoices/INV-2025-0001.pdf"
     */
    String saveInvoicePdf(String invoiceNumber, byte[] pdfBytes);

    /**
     * Stores a generated cancellation invoice PDF.
     *
     * Example returned path:
     *   "cancellations/CINV-2025-0001.pdf"
     */
    String saveCancellationInvoicePdf(String cancellationInvoiceNumber, byte[] pdfBytes);

    /**
     * Loads the raw PDF bytes using the previously stored relative path.
     *
     * Throws an exception if the file does not exist or cannot be read.
     */
    byte[] load(String relativePath);
}
