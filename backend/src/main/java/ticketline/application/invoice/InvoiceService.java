package ticketline.application.invoice;

import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Ticket;

import java.util.List;

/**
 * Service responsible for invoice creation, retrieval, cancellation
 * and access control (ownership validation).
 *
 * Notes:
 * - Invoice creation is triggered during checkout after successful payment.
 * - Read operations (history/download) must be restricted to the rightful owner.
 * - Ownership is validated using the authenticated principal (JWT subject), i.e. username/email.
 */
public interface InvoiceService {

    /**
     * Creates an invoice for the given order.
     *
     * If an invoice already exists for the order, the existing invoice is returned.
     *
     * @param orderId       the order id
     * @param customerInfo  snapshot of customer data to be printed on the invoice
     * @param tickets       purchased tickets for this order
     * @return created or existing invoice DTO
     */
    InvoiceDTO createInvoice(Long orderId, String customerInfo, List<Ticket> tickets);

    /**
     * Creates an invoice for the given order including merch/rewards and points discounts.
     *
     * If an invoice already exists for the order, the existing invoice is returned.
     *
     * @param orderId       the order id
     * @param customerInfo  snapshot of customer data to be printed on the invoice
     * @param tickets       purchased tickets for this order
     * @param cartItems     cart items for merch and rewards
     * @param pointsDiscount points discount applied in EUR
     * @return created or existing invoice DTO
     */
    InvoiceDTO createInvoice(Long orderId, String customerInfo, List<Ticket> tickets,
                             List<CartItem> cartItems, int pointsDiscount);

    /**
     * Retrieves a single invoice (NO access control).
     *
     * Prefer using {@link #getInvoiceForUser(Long, String)} from controllers.
     *
     * @param invoiceId the invoice id
     * @return InvoiceDTO
     */
    InvoiceDTO getInvoice(Long invoiceId);

    /**
     * Retrieves a single invoice for the authenticated user.
     *
     * Access control:
     * - invoice must belong to the user identified by {@code principalName}.
     *
     * @param invoiceId      the invoice id
     * @param principalName  authenticated principal (JWT subject), e.g. username/email
     * @return InvoiceDTO
     */
    InvoiceDTO getInvoiceForUser(Long invoiceId, String principalName);

    /**
     * Retrieves all invoices associated with a given order (NO access control).
     *
     * Prefer creating a "history" endpoint that uses user-scoped queries.
     *
     * @param orderId the order id
     * @return list of invoices
     */
    List<InvoiceDTO> getInvoicesByOrderId(Long orderId);

    /**
     * Generates and returns a PDF document for the given invoice (NO access control).
     *
     * Prefer using {@link #getInvoicePdfForUser(Long, String)} from controllers.
     *
     * @param invoiceId the invoice id
     * @return PDF as a byte array
     */
    byte[] getInvoicePdf(Long invoiceId);

    /**
     * Generates and returns a PDF document for the given invoice for the authenticated user.
     *
     * Access control:
     * - invoice must belong to the user identified by {@code principalName}.
     *
     * @param invoiceId      the invoice id
     * @param principalName  authenticated principal (JWT subject), e.g. username/email
     * @return PDF bytes
     */
    byte[] getInvoicePdfForUser(Long invoiceId, String principalName);

    /**
     * Creates a cancellation (storno) invoice for the given invoice (NO access control).
     *
     * Prefer using {@link #createCancellationInvoiceForUser(Long, String)} from controllers.
     *
     * @param invoiceId the original invoice to cancel
     * @return cancellation invoice DTO
     */
    CancellationInvoiceDTO createCancellationInvoice(Long invoiceId);

    /**
     * Creates a cancellation (storno) invoice for the given invoice for the authenticated user.
     *
     * Access control:
     * - original invoice must belong to the user identified by {@code principalName}.
     *
     * @param invoiceId      the original invoice to cancel
     * @param principalName  authenticated principal (JWT subject), e.g. username/email
     * @return cancellation invoice DTO
     */
    CancellationInvoiceDTO createCancellationInvoiceForUser(Long invoiceId, String principalName);

    /**
     * Returns the PDF of a cancellation (storno) invoice (NO access control).
     *
     * Prefer using {@link #getCancellationInvoicePdfForUser(Long, String)} from controllers.
     *
     * @param cancellationInvoiceId the cancellation invoice identifier
     * @return PDF bytes
     */
    byte[] getCancellationInvoicePdf(Long cancellationInvoiceId);

    /**
     * Returns the PDF of a cancellation (storno) invoice for the authenticated user.
     *
     * Access control:
     * - cancellation invoice must belong to the user identified by {@code principalName}
     *   via its original invoice.
     *
     * @param cancellationInvoiceId the cancellation invoice identifier
     * @param principalName         authenticated principal (JWT subject), e.g. username/email
     * @return PDF bytes
     */
    byte[] getCancellationInvoicePdfForUser(Long cancellationInvoiceId, String principalName);

    /**
     * Ensures that the invoice belongs to the user identified by {@code principalName}.
     * Intended for internal use by "ForUser" methods.
     *
     * @param principalName authenticated principal (JWT subject), e.g. username/email
     * @param invoiceId     the invoice id
     */
    void checkRightfulOwner(String principalName, Long invoiceId);
}
