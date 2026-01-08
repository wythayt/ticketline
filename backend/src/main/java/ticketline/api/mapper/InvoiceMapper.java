package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;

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

        List<InvoiceItem> items = invoice.getItems();

        List<InvoiceItemDTO> itemDtos = (items == null)
            ? List.of()
            : items.stream()
            .map(itemMapper::toDto)
            .toList();

        return new InvoiceDTO(
            invoice.getInvoiceId(),
            invoice.getInvoiceNumber(),
            invoice.getOrderId(),
            invoice.getCreatedAt(),
            invoice.getTotalAmount(),
            invoice.getVatAmount(),
            invoice.getCustomerInfo(),
            invoice.getSellerInfo(),
            itemDtos
        );
    }
}
