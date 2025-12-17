package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;

import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

/**
 * Maps invoice domain entities into PDF-specific data structures
 * used by InvoicePdfGeneratorService.
 */
@Component
public class InvoicePdfMapper {

    /**
     * Converts an Invoice entity into the data model required for PDF rendering.
     *
     * @param invoice the domain invoice entity
     * @return populated InvoicePdfData
     */
    public InvoicePdfData toPdfData(Invoice invoice) {
        InvoicePdfData data = new InvoicePdfData();

        data.setInvoiceNumber(invoice.getInvoiceNumber());
        data.setCreatedAt(invoice.getCreatedAt());
        data.setSellerInfo(invoice.getSellerInfo());
        data.setCustomerInfo(invoice.getCustomerInfo());
        data.setTotalAmount(invoice.getTotalAmount());
        data.setVatAmount(invoice.getVatAmount());

        data.setItems(
            invoice.getItems().stream()
                .map(this::toPdfItem)
                .toList()
        );

        return data;
    }

    /**
     * Converts a single invoice item into its PDF representation.
     *
     * @param item the domain invoice item
     * @return InvoicePdfItemData for PDF generation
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
     * Maps a CancellationInvoice into the PDF data model.
     * Applies reversed amounts and includes reference to the original invoice.
     *
     * @param ci the cancellation invoice entity
     * @return populated InvoicePdfData for PDF generation
     */
    public InvoicePdfData toCancellationPdfData(CancellationInvoice ci) {
        InvoicePdfData data = new InvoicePdfData();

        data.setCancellation(true);
        data.setInvoiceNumber(ci.getCancellationInvoiceNumber());
        data.setCreatedAt(ci.getCreatedAt());
        data.setSellerInfo(ci.getSellerInfo());
        data.setCustomerInfo(ci.getCustomerInfo());

        data.setTotalAmount(ci.getTotalRefundAmount());
        data.setVatAmount(ci.getVatRefundAmount());
        data.setOriginalInvoiceNumber(ci.getOriginalInvoiceNumber());

        data.setItems(
            ci.getItems().stream()
                .map(item -> {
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
                })
                .toList()
        );

        return data;
    }

}
