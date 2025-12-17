package ticketline.application.invoice;

import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import java.util.List;

/**
 * Service responsible for invoice creation, retrieval, cancellation
 * and validation of ownership.
 */
public interface InvoiceService {

    /**
     * Creates a new invoice for the given order.
     *
     * @param orderId   the order to invoice
     * @param userData  raw user billing information (temporary)
     * @return created InvoiceDTO
     */
    InvoiceDTO createInvoice(Long orderId, String userData); //TODO: Change userData to UserDTO

    /**
     * Retrieves a single invoice.
     *
     * @param invoiceId the invoice id
     * @return InvoiceDTO
     */
    InvoiceDTO getInvoice(Long invoiceId);

    /**
     * Retrieves all invoices associated with a given order.
     *
     * @param orderId the order id
     * @return list of invoices
     */
    List<InvoiceDTO> getInvoicesByOrderId(Long orderId);


    /**
     * Generates and returns a PDF document for the given invoice.
     * Used by the API to provide a downloadable invoice file.
     *
     * @param invoiceId the invoice id
     * @return PDF as a byte array
     */
    byte[] getInvoicePdf(Long invoiceId);

    /**
     * Ensures that the invoice belongs to the given user.
     *
     * @param userId    the requesting user
     * @param invoiceId the invoice id
     */
    void checkRightfulOwner(Long userId, Long invoiceId);

    /**
     * Creates a cancellation (storno) invoice for the given invoice.
     * The cancellation invoice contains reversed amounts and references
     * the original invoice.
     *
     * @param invoiceId the original invoice to cancel
     * @return created cancellation invoice as InvoiceDTO
     */
    CancellationInvoiceDTO createCancellationInvoice(Long invoiceId);

    /**
     * Returns the PDF of a cancellation (storno) invoice.
     *
     * @param cancellationInvoiceId the cancellation invoice identifier
     * @return PDF bytes
     */
    byte[] getCancellationInvoicePdf(Long cancellationInvoiceId);


}
