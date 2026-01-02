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
        if (item == null) return null;

        InvoiceItemDTO dto = new InvoiceItemDTO();
        dto.id = item.getId();
        dto.itemName = item.getItemName();
        dto.performanceDate = item.getPerformanceDate();
        dto.venue = item.getVenue();
        dto.city = item.getCity();
        dto.sector = item.getSector();
        dto.seat = item.getSeat();
        dto.priceNet = item.getPriceNet();
        dto.priceVat = item.getPriceVat();
        dto.priceGross = item.getPriceGross();
        return dto;
    }
}
