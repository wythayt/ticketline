package ticketline.api.endpoint;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.application.invoice.InvoiceService;

/**
 * REST endpoint for managing invoices.
 *
 * Responsibilities:
 * - Create invoices for orders
 * - Retrieve invoice details
 * - Provide downloadable PDF versions of invoices
 *
 * NOTE:
 *   Authentication and access control will be added later
 *   once the user system is implemented.
 */
@RestController
@RequestMapping("/api/invoice")
public class InvoiceEndpoint {

    private final InvoiceService invoiceService;

    public InvoiceEndpoint(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Creates a new invoice for a given order.
     *
     * @param orderId ID of the order for which the invoice should be created
     * @return generated InvoiceDTO
     *
     * TODO: Replace temporary "TEMP CUSTOMER" with actual authenticated user data
     * TODO: Accept UserInvoiceDTO from the request once user profile exists
     */
    @PostMapping("/{orderId}")
    public InvoiceDTO createInvoice(@PathVariable("orderId") Long orderId) {
        return invoiceService.createInvoice(orderId, "TEMP CUSTOMER");
    }

    /**
     * Retrieves a single invoice by its ID.
     *
     * @param invoiceId invoice identifier
     * @return InvoiceDTO containing invoice details
     *
     * TODO: Add access check: allow only invoice owner
     */
    @GetMapping("/{invoiceId}")
    public InvoiceDTO getInvoice(@PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.getInvoice(invoiceId);
    }

    /**
     * Returns the invoice PDF as a binary stream.
     *
     * @param invoiceId invoice identifier
     * @return ResponseEntity containing PDF bytes with correct headers
     *
     * TODO: Verify user ownership before returning PDF
     */
    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<byte[]> getInvoicePdf(@PathVariable("invoiceId") Long invoiceId) {
        byte[] pdf = invoiceService.getInvoicePdf(invoiceId);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    /**
     * Creates a cancellation (storno) invoice for the given invoice.
     *
     * @param invoiceId the original invoice id
     * @return created CancellationInvoiceDTO
     *
     * TODO: Add access check: allow only invoice owner
     */
    @PostMapping("/{invoiceId}/cancel")
    public CancellationInvoiceDTO createCancellationInvoice(
        @PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.createCancellationInvoice(invoiceId);
    }

    /**
     * Returns the cancellation invoice PDF as a binary stream.
     *
     * @param id the cancellation invoice id
     * @return PDF file as ResponseEntity<byte[]>
     *
     * TODO: Add ownership verification
     */
    @GetMapping("/cancellation/{id}/pdf")
    public ResponseEntity<byte[]> getCancellationPdf(
        @PathVariable("id") Long id) {
        byte[] pdf = invoiceService.getCancellationInvoicePdf(id);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

}
