package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.domain.model.invoice.InvoiceItem;

/**
 * Maps InvoiceItem domain entities to API-facing InvoiceItemDTO objects.
 */
@Component
public class InvoiceItemMapper {

    /**
     * Converts a domain invoice item into an InvoiceItemDTO.
     *
     * @param item the domain invoice item
     * @return mapped InvoiceItemDTO
     */
    public InvoiceItemDTO toDto(InvoiceItem item) {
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
