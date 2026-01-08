package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.dto.invoice.CancellationInvoiceItemDTO;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;

import java.util.List;

/**
 * Maps {@link CancellationInvoice} domain entities to {@link CancellationInvoiceDTO}.
 */
@Component
public class CancellationInvoiceMapper {

    /**
     * Converts a domain cancellation invoice into its API DTO representation.
     *
     * @param ci cancellation invoice domain entity
     * @return mapped CancellationInvoiceDTO, or null if input is null
     */
    public CancellationInvoiceDTO toDto(CancellationInvoice ci) {
        if (ci == null) {
            return null;
        }

        List<CancellationInvoiceItemDTO> items = ci.getItems() == null
            ? List.of()
            : ci.getItems().stream()
            .map(this::mapItem)
            .toList();

        return new CancellationInvoiceDTO(
            ci.getCancellationInvoiceId(),
            ci.getCancellationInvoiceNumber(),
            ci.getOriginalInvoiceId(),
            ci.getOriginalInvoiceNumber(),
            ci.getCreatedAt(),
            ci.getTotalRefundAmount(),
            ci.getVatRefundAmount(),
            ci.getCustomerInfo(),
            ci.getSellerInfo(),
            items
        );
    }

    /**
     * Maps a single cancellation invoice item to its DTO.
     */
    private CancellationInvoiceItemDTO mapItem(CancellationInvoiceItem item) {
        if (item == null) {
            return null;
        }

        return new CancellationInvoiceItemDTO(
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
