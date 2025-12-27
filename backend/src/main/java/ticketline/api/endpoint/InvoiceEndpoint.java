package ticketline.api.endpoint;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.application.invoice.InvoiceService;

/**
 * REST endpoint for accessing invoices and invoice PDFs.
 *
 * Invoices are created automatically during checkout after successful payment.
 * This endpoint only provides read access and cancellation operations.
 */
@RestController
@RequestMapping("/api/invoice")
public class InvoiceEndpoint {

    private final InvoiceService invoiceService;

    public InvoiceEndpoint(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Returns invoice details by invoice ID.
     *
     * @param invoiceId the unique identifier of the invoice
     * @return invoice data transfer object
     */
    @GetMapping("/{invoiceId}")
    public InvoiceDTO getInvoice(@PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.getInvoice(invoiceId);
    }

    /**
     * Returns the invoice as a PDF file.
     *
     * The response contains a Content-Disposition header
     * so the browser downloads the file instead of displaying it.
     *
     * @param invoiceId the unique identifier of the invoice
     * @return PDF file as byte array wrapped in HTTP response
     */
    @GetMapping(value = "/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getInvoicePdf(@PathVariable("invoiceId") Long invoiceId) {
        byte[] pdf = invoiceService.getInvoicePdf(invoiceId);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"invoice-" + invoiceId + ".pdf\"")
            .body(pdf);
    }

    /**
     * Creates a cancellation (storno) invoice for an existing invoice.
     *
     * Note: Access control should be added to ensure
     * that the invoice belongs to the authenticated user.
     *
     * @param invoiceId the ID of the original invoice
     * @return cancellation invoice DTO
     */
    @PostMapping("/{invoiceId}/cancel")
    public CancellationInvoiceDTO createCancellationInvoice(
        @PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.createCancellationInvoice(invoiceId);
    }

    /**
     * Returns the cancellation invoice as a PDF file.
     *
     * @param id the unique identifier of the cancellation invoice
     * @return PDF file as byte array wrapped in HTTP response
     */
    @GetMapping(value = "/cancellation/{id}/pdf",
        produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getCancellationPdf(@PathVariable("id") Long id) {
        byte[] pdf = invoiceService.getCancellationInvoicePdf(id);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"cancellation-invoice-" + id + ".pdf\"")
            .body(pdf);
    }
}
