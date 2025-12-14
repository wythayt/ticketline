package ticketline.application.invoice;

import ticketline.infrastructure.pdf.dto.InvoicePdfData;

/**
 * Service responsible for generating binary PDF documents for invoices
 * and cancellation invoices.
 *
 * This component defines the high-level contract for PDF production.
 * The actual implementation (e.g., OpenPDF) lives in the infrastructure layer.
 */
public interface InvoicePdfGeneratorService {

    /**
     * Generates a PDF document for a regular invoice.
     *
     * @param data the fully populated data model required for rendering the invoice PDF
     * @return a byte array representing a valid PDF document
     */
    byte[] generateInvoicePdf(InvoicePdfData data);

    /**
     * Generates a PDF document for a cancellation invoice.
     *
     * @param data the fully populated data model required for rendering
     *             the cancellation invoice PDF
     * @return a byte array representing a valid PDF document
     */
    byte[] generateCancellationInvoicePdf(InvoicePdfData data);
}
