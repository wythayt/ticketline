package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.invoice.CancellationInvoice;

import java.util.Optional;

public interface CancellationInvoiceRepository extends JpaRepository<CancellationInvoice, Long> {

    /**
     * Retrieves the cancellation invoice created for the given original invoice.
     * Used to ensure that only one cancellation invoice is generated per invoice.
     *
     * @param invoiceId the original invoice id
     * @return Optional containing the cancellation invoice if present
     */
    Optional<CancellationInvoice> findFirstByOriginalInvoiceId(Long invoiceId);
}
