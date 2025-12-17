package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.CancellationInvoiceItemDTO;
import ticketline.domain.model.invoice.CancellationInvoice;

@Component
public class CancellationInvoiceMapper {

    /**
     * Maps a CancellationInvoice entity into its API DTO representation.
     *
     * @param ci the cancellation invoice entity
     * @return mapped CancellationInvoiceDTO
     */
    public CancellationInvoiceDTO toDto(CancellationInvoice ci) {
        CancellationInvoiceDTO dto = new CancellationInvoiceDTO();

        dto.cancellationInvoiceId = ci.getCancellationInvoiceId();
        dto.cancellationInvoiceNumber = ci.getCancellationInvoiceNumber();
        dto.originalInvoiceId = ci.getOriginalInvoiceId();
        dto.originalInvoiceNumber = ci.getOriginalInvoiceNumber();
        dto.createdAt = ci.getCreatedAt();
        dto.customerInfo = ci.getCustomerInfo();
        dto.sellerInfo = ci.getSellerInfo();
        dto.totalRefundAmount = ci.getTotalRefundAmount();
        dto.vatRefundAmount = ci.getVatRefundAmount();

        dto.items = ci.getItems().stream()
            .map(item -> {
                var i = new CancellationInvoiceItemDTO();
                i.id = item.getId();
                i.itemName = item.getItemName();
                i.performanceDate = item.getPerformanceDate();
                i.venue = item.getVenue();
                i.city = item.getCity();
                i.sector = item.getSector();
                i.seat = item.getSeat();
                i.priceNet = item.getPriceNet();
                i.priceVat = item.getPriceVat();
                i.priceGross = item.getPriceGross();
                return i;
            }).toList();

        return dto;
    }
}
