package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.domain.model.invoice.Invoice;

/**
 * Maps Invoice domain entities to API-facing InvoiceDTO objects.
 */
@Component
public class InvoiceMapper {

    private final InvoiceItemMapper itemMapper;

    public InvoiceMapper(InvoiceItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    /**
     * Converts a domain Invoice into an InvoiceDTO.
     *
     * @param invoice the domain invoice entity
     * @return mapped InvoiceDTO
     */
    public InvoiceDTO toDto(Invoice invoice) {
        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceId = invoice.getInvoiceId();
        dto.invoiceNumber = invoice.getInvoiceNumber();
        dto.orderId = invoice.getOrderId();
        dto.createdAt = invoice.getCreatedAt();
        dto.customerInfo = invoice.getCustomerInfo();
        dto.sellerInfo = invoice.getSellerInfo();
        dto.totalAmount = invoice.getTotalAmount();
        dto.vatAmount = invoice.getVatAmount();

        dto.items = invoice.getItems().stream()
            .map(itemMapper::toDto)
            .toList();

        return dto;
    }
}
