package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.domain.model.invoice.InvoiceItem;

/**
 * Maps {@link InvoiceItem} domain entities to {@link InvoiceItemDTO}.
 */
@Component
public class InvoiceItemMapper {

    /**
     * Converts a domain invoice item to its DTO representation.
     *
     * @param item invoice item domain entity
     * @return mapped InvoiceItemDTO or null if input is null
     */
    public InvoiceItemDTO toDto(InvoiceItem item) {
        if (item == null) {
            return null;
        }

        return new InvoiceItemDTO(
            item.getId(),
            item.getItemName(),
            item.getPerformanceDate(),
            item.getVenue(),
            item.getCity(),
            item.getSector(),
            item.getSeat(),
            item.getPriceNet(),
            item.getPriceVat(),
            item.getPriceGross()
        );
    }
}
