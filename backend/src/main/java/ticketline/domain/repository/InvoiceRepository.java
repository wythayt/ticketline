package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.invoice.Invoice;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /**
     * Finds an invoice by its invoice number.
     *
     * @param invoiceNumber the unique invoice number (e.g., INV-2025-000001)
     * @return an Optional containing the invoice if found
     */
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    /**
     * Retrieves all invoices linked to a specific order.
     *
     * @param orderId the order id
     * @return list of invoices for the given order
     */
    List<Invoice> findAllByOrderId(Long orderId);

    /**
     * Retrieves the first invoice associated with the given order.
     * Used to check whether an invoice already exists so its invoice number can be reused.
     *
     * @param orderId the order id
     * @return Optional containing the invoice if present
     */
    Optional<Invoice> findFirstByOrderId(Long orderId);
}
