package ticketline.api.endpoint;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.application.invoice.InvoiceService;

/**
 * REST endpoint for accessing invoices and invoice PDFs.
 *
 * Notes:
 * - This endpoint is intended for "Purchase history" pages (download/view PDFs).
 * - All operations are access-controlled: only the rightful owner can access an invoice.
 * - Invoice creation happens during checkout after successful payment.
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
     * Access control:
     * - The authenticated user must be the owner of the invoice/order.
     *
     * @param invoiceId the unique identifier of the invoice
     * @param auth Spring Security authentication (JWT subject is available via auth.getName())
     * @return invoice data transfer object
     */
    @GetMapping("/{invoiceId}")
    public InvoiceDTO getInvoice(
        @PathVariable("invoiceId") Long invoiceId,
        Authentication auth
    ) {
        return invoiceService.getInvoiceForUser(invoiceId, auth.getName());
    }

    /**
     * Returns the invoice as a PDF file.
     *
     * The response contains a Content-Disposition header
     * so the browser downloads the file instead of displaying it.
     *
     * Access control:
     * - The authenticated user must be the owner of the invoice/order.
     *
     * @param invoiceId the unique identifier of the invoice
     * @param auth Spring Security authentication (JWT subject is available via auth.getName())
     * @return PDF file as byte array wrapped in HTTP response
     */
    @GetMapping(value = "/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getInvoicePdf(
        @PathVariable("invoiceId") Long invoiceId,
        Authentication auth
    ) {
        byte[] pdf = invoiceService.getInvoicePdfForUser(invoiceId, auth.getName());

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"invoice-" + invoiceId + ".pdf\"")
            .body(pdf);
    }

    /**
     * Creates a cancellation (storno) invoice for an existing invoice.
     *
     * Access control:
     * - The authenticated user must be the owner of the original invoice/order.
     *
     * @param invoiceId the ID of the original invoice
     * @param auth Spring Security authentication (JWT subject is available via auth.getName())
     * @return cancellation invoice DTO
     */
    @PostMapping("/{invoiceId}/cancel")
    public CancellationInvoiceDTO createCancellationInvoice(
        @PathVariable("invoiceId") Long invoiceId,
        Authentication auth
    ) {
        return invoiceService.createCancellationInvoiceForUser(invoiceId, auth.getName());
    }

    /**
     * Returns the cancellation invoice as a PDF file.
     *
     * Access control:
     * - The authenticated user must be the owner of the original invoice/order.
     *
     * @param id the unique identifier of the cancellation invoice
     * @param auth Spring Security authentication (JWT subject is available via auth.getName())
     * @return PDF file as byte array wrapped in HTTP response
     */
    @GetMapping(value = "/cancellation/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getCancellationPdf(
        @PathVariable("id") Long id,
        Authentication auth
    ) {
        byte[] pdf = invoiceService.getCancellationInvoicePdfForUser(id, auth.getName());

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"cancellation-invoice-" + id + ".pdf\"")
            .body(pdf);
    }
}
