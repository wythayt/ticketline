package ticketline.api.endpoint;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.application.invoice.InvoiceService;

/**
 * REST endpoint for downloading invoice PDFs for the currently authenticated user.
 *
 * Only authenticated users may access this endpoint, and each user can only
 * download invoices that belong to them. Ownership is enforced by the
 * InvoiceService via checkRightfulOwner(...).
 */
@RestController
@RequestMapping("/api/invoices")
public class InvoicePdfEndpoint {

    private final InvoiceService invoiceService;

    public InvoicePdfEndpoint(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Downloads the PDF for a given invoice, if the current user owns it.
     *
     * Example:
     *   GET /api/invoices/123/pdf
     */
    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<Resource> downloadInvoicePdf(@PathVariable("invoiceId") Long invoiceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String principalName = authentication != null ? authentication.getName() : null;

        // This method throws AccessDeniedException if the invoice does not belong to the user.
        InvoiceDTO invoice = invoiceService.getInvoiceForUser(invoiceId, principalName);
        byte[] pdfBytes = invoiceService.getInvoicePdfForUser(invoiceId, principalName);

        ByteArrayResource resource = new ByteArrayResource(pdfBytes);

        String fileName = "invoice-" + invoice.invoiceNumber() + ".pdf";

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fileName + "\""
            )
            .body(resource);
    }
}
