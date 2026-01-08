package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.util.List;

/**
 * Maps invoice domain entities to PDF data models.
 */
@Component
public class InvoicePdfMapper {

    /**
     * Maps an invoice entity to PDF data.
     *
     * @param invoice invoice domain entity
     * @return PDF data model or null if input is null
     */
    public InvoicePdfData toPdfData(Invoice invoice) {
        if (invoice == null) return null;

        InvoicePdfData data = new InvoicePdfData();
        data.setInvoiceNumber(invoice.getInvoiceNumber());
        data.setCreatedAt(invoice.getCreatedAt());
        data.setSellerInfo(invoice.getSellerInfo());
        data.setCustomerInfo(invoice.getCustomerInfo());
        data.setTotalAmount(invoice.getTotalAmount());
        data.setVatAmount(invoice.getVatAmount());

        List<InvoiceItem> items = invoice.getItems() == null ? List.of() : invoice.getItems();
        data.setItems(items.stream().map(this::toPdfItem).toList());

        return data;
    }

    /**
     * Maps a cancellation invoice entity to PDF data.
     *
     * @param ci cancellation invoice entity
     * @return PDF data model or null if input is null
     */
    public InvoicePdfData toCancellationPdfData(CancellationInvoice ci) {
        if (ci == null) return null;

        InvoicePdfData data = new InvoicePdfData();
        data.setCancellation(true);
        data.setInvoiceNumber(ci.getCancellationInvoiceNumber());
        data.setCreatedAt(ci.getCreatedAt());
        data.setSellerInfo(ci.getSellerInfo());
        data.setCustomerInfo(ci.getCustomerInfo());
        data.setTotalAmount(ci.getTotalRefundAmount());
        data.setVatAmount(ci.getVatRefundAmount());
        data.setOriginalInvoiceNumber(ci.getOriginalInvoiceNumber());

        List<CancellationInvoiceItem> items = ci.getItems() == null ? List.of() : ci.getItems();
        data.setItems(items.stream().map(this::toPdfItem).toList());

        return data;
    }

    /**
     * Maps an invoice item to PDF item data.
     *
     * @param item invoice item
     * @return PDF item data
     */
    private InvoicePdfItemData toPdfItem(InvoiceItem item) {
        InvoicePdfItemData dto = new InvoicePdfItemData();
        dto.setItemName(item.getItemName());
        dto.setPerformanceDate(item.getPerformanceDate());
        dto.setVenue(item.getVenue());
        dto.setCity(item.getCity());
        dto.setSector(item.getSector());
        dto.setSeat(item.getSeat());
        dto.setPriceNet(item.getPriceNet());
        dto.setPriceVat(item.getPriceVat());
        dto.setPriceGross(item.getPriceGross());
        return dto;
    }

    /**
     * Maps a cancellation invoice item to PDF item data.
     *
     * @param item cancellation invoice item
     * @return PDF item data
     */
    private InvoicePdfItemData toPdfItem(CancellationInvoiceItem item) {
        InvoicePdfItemData dto = new InvoicePdfItemData();
        dto.setItemName(item.getItemName());
        dto.setPerformanceDate(item.getPerformanceDate());
        dto.setVenue(item.getVenue());
        dto.setCity(item.getCity());
        dto.setSector(item.getSector());
        dto.setSeat(item.getSeat());
        dto.setPriceNet(item.getPriceNet());
        dto.setPriceVat(item.getPriceVat());
        dto.setPriceGross(item.getPriceGross());
        return dto;
    }
}
