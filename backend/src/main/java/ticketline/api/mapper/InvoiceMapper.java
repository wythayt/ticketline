package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.domain.model.invoice.Invoice;

import java.util.List;

/**
 * Maps {@link Invoice} domain entities to {@link InvoiceDTO}.
 */
@Component
public class InvoiceMapper {

    private final InvoiceItemMapper itemMapper;

    /**
     * Creates the mapper with the required item mapper.
     *
     * @param itemMapper mapper for invoice line items
     */
    public InvoiceMapper(InvoiceItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    /**
     * Converts a domain invoice to its DTO representation.
     *
     * @param invoice invoice domain entity
     * @return mapped InvoiceDTO or null if input is null
     */
    public InvoiceDTO toDto(Invoice invoice) {
        if (invoice == null) return null;

        InvoiceDTO dto = new InvoiceDTO();
        dto.invoiceId = invoice.getInvoiceId();
        dto.invoiceNumber = invoice.getInvoiceNumber();
        dto.orderId = invoice.getOrderId();
        dto.createdAt = invoice.getCreatedAt();
        dto.customerInfo = invoice.getCustomerInfo();
        dto.sellerInfo = invoice.getSellerInfo();
        dto.totalAmount = invoice.getTotalAmount();
        dto.vatAmount = invoice.getVatAmount();

        List<?> items = invoice.getItems();
        dto.items = (items == null)
            ? List.of()
            : invoice.getItems().stream()
            .map(itemMapper::toDto)
            .toList();

        return dto;
    }
}
