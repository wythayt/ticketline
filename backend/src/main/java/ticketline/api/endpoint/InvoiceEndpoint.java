package ticketline.api.endpoint;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.application.invoice.InvoiceService;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceEndpoint {

    private final InvoiceService invoiceService;

    public InvoiceEndpoint(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Invoice is created automatically during checkout payment.
     * This endpoint is only for retrieving invoice details by id.
     */
    @GetMapping("/{invoiceId}")
    public InvoiceDTO getInvoice(@PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.getInvoice(invoiceId);
    }

    /**
     * Returns the invoice PDF.
     * Adds Content-Disposition so browser downloads it as a file.
     */
    @GetMapping(value = "/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getInvoicePdf(@PathVariable("invoiceId") Long invoiceId) {
        byte[] pdf = invoiceService.getInvoicePdf(invoiceId);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"invoice-" + invoiceId + ".pdf\"")
            .body(pdf);
    }

    /**
     * Optional: cancellation invoice (storno).
     * You can keep it, but later you should check that invoice belongs to the user.
     */
    @PostMapping("/{invoiceId}/cancel")
    public CancellationInvoiceDTO createCancellationInvoice(@PathVariable("invoiceId") Long invoiceId) {
        return invoiceService.createCancellationInvoice(invoiceId);
    }

    /**
     * Returns cancellation invoice PDF.
     */
    @GetMapping(value = "/cancellation/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getCancellationPdf(@PathVariable("id") Long id) {
        byte[] pdf = invoiceService.getCancellationInvoicePdf(id);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"cancellation-invoice-" + id + ".pdf\"")
            .body(pdf);
    }
}
