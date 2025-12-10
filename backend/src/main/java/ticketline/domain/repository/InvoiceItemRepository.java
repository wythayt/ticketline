package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.invoice.InvoiceItem;

import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
    /**
     * Retrieves all invoice items belonging to the given invoice.
     *
     * @param invoiceId the invoice id
     * @return list of items for the specified invoice
     */
    List<InvoiceItem> findByInvoice_InvoiceId(Long invoiceId);
}