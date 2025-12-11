package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.api.mapper.InvoicePdfMapper;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InvoicePdfMapper.
 * Ensures correct conversion of Invoice and InvoiceItem entities to PDF-specific DTOs.
 */
public class InvoicePdfMapperTest {

    private final InvoicePdfMapper mapper = new InvoicePdfMapper();

    @Test
    void toPdfData_mapsInvoiceFieldsCorrectly() {
        // Given
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-2025-000123");
        invoice.setCreatedAt(Instant.now());
        invoice.setSellerInfo("Seller GmbH");
        invoice.setCustomerInfo("John Doe");
        invoice.setTotalAmount(100.0);
        invoice.setVatAmount(20.0);
        invoice.setItems(List.of());

        // When
        InvoicePdfData data = mapper.toPdfData(invoice);

        // Then
        assertEquals("INV-2025-000123", data.getInvoiceNumber());
        assertEquals(invoice.getCreatedAt(), data.getCreatedAt());
        assertEquals("Seller GmbH", data.getSellerInfo());
        assertEquals("John Doe", data.getCustomerInfo());
        assertEquals(100.0, data.getTotalAmount());
        assertEquals(20.0, data.getVatAmount());
        assertTrue(data.getItems().isEmpty());
    }

    @Test
    void toPdfItem_mapsInvoiceItemCorrectly() {
        // Given
        InvoiceItem item = new InvoiceItem();
        item.setItemName("Concert Ticket");
        item.setPerformanceDate("2025-02-01T20:00Z");
        item.setVenue("Main Hall");
        item.setCity("Vienna");
        item.setSector("A");
        item.setSeat("12");
        item.setPriceNet(40.0);
        item.setPriceVat(8.0);
        item.setPriceGross(48.0);

        // When
        InvoicePdfItemData dto = invokeToPdfItem(item);

        // Then
        assertEquals("Concert Ticket", dto.getItemName());
        assertEquals("2025-02-01T20:00Z", dto.getPerformanceDate());
        assertEquals("Main Hall", dto.getVenue());
        assertEquals("Vienna", dto.getCity());
        assertEquals("A", dto.getSector());
        assertEquals("12", dto.getSeat());
        assertEquals(40.0, dto.getPriceNet());
        assertEquals(8.0, dto.getPriceVat());
        assertEquals(48.0, dto.getPriceGross());
    }

    @Test
    void toPdfData_mapsItemListCorrectly() {
        // Given
        InvoiceItem item1 = new InvoiceItem();
        item1.setItemName("A");
        item1.setPerformanceDate("D1");

        InvoiceItem item2 = new InvoiceItem();
        item2.setItemName("B");
        item2.setPerformanceDate("D2");

        Invoice invoice = new Invoice();
        invoice.setItems(List.of(item1, item2));

        // When
        InvoicePdfData data = mapper.toPdfData(invoice);

        // Then
        assertEquals(2, data.getItems().size());
        assertEquals("A", data.getItems().get(0).getItemName());
        assertEquals("B", data.getItems().get(1).getItemName());
    }

    @Test
    void toCancellationPdfData_mapsCancellationInvoiceCorrectly() {
        // Given
        CancellationInvoice ci = new CancellationInvoice();
        ci.setCancellationInvoiceNumber("CIN-2025-000777");
        ci.setOriginalInvoiceNumber("INV-2025-000100");
        ci.setCreatedAt(Instant.now());
        ci.setCustomerInfo("Jane Smith");
        ci.setSellerInfo("TicketLine GmbH");
        ci.setTotalRefundAmount(-80.0);
        ci.setVatRefundAmount(-20.0);

        CancellationInvoiceItem item = new CancellationInvoiceItem();
        item.setItemName("Test Event");
        item.setPerformanceDate("2025-03-15T19:00Z");
        item.setVenue("Arena");
        item.setCity("Vienna");
        item.setSector("B");
        item.setSeat("10");
        item.setPriceNet(-60.0);
        item.setPriceVat(-20.0);
        item.setPriceGross(-80.0);
        item.setCancellationInvoice(ci);

        ci.setItems(List.of(item));

        // When
        InvoicePdfData data = mapper.toCancellationPdfData(ci);

        // Then
        assertTrue(data.isCancellation());
        assertEquals("CIN-2025-000777", data.getInvoiceNumber());
        assertEquals("INV-2025-000100", data.getOriginalInvoiceNumber());
        assertEquals(-80.0, data.getTotalAmount());
        assertEquals(-20.0, data.getVatAmount());
        assertEquals("Jane Smith", data.getCustomerInfo());
        assertEquals("TicketLine GmbH", data.getSellerInfo());

        assertEquals(1, data.getItems().size());
        InvoicePdfItemData mapped = data.getItems().get(0);

        assertEquals("Test Event", mapped.getItemName());
        assertEquals("2025-03-15T19:00Z", mapped.getPerformanceDate());
        assertEquals("Arena", mapped.getVenue());
        assertEquals("Vienna", mapped.getCity());
        assertEquals("B", mapped.getSector());
        assertEquals("10", mapped.getSeat());
        assertEquals(-60.0, mapped.getPriceNet());
        assertEquals(-20.0, mapped.getPriceVat());
        assertEquals(-80.0, mapped.getPriceGross());
    }
    // Helper to access private method toPdfItem()
    private InvoicePdfItemData invokeToPdfItem(InvoiceItem item) {
        try {
            var method = InvoicePdfMapper.class.getDeclaredMethod("toPdfItem", InvoiceItem.class);
            method.setAccessible(true);
            return (InvoicePdfItemData) method.invoke(mapper, item);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
