package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.api.mapper.InvoiceItemMapper;
import ticketline.api.mapper.InvoiceMapper;
import ticketline.domain.model.invoice.Invoice;
import ticketline.domain.model.invoice.InvoiceItem;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InvoiceMapper.
 * Ensures correct mapping from Invoice domain entities to InvoiceDTO.
 */
public class InvoiceMapperTest {

    @Test
    void toDto_mapsBasicFieldsCorrectly() {
        // Given
        InvoiceItemMapper itemMapper = mock(InvoiceItemMapper.class);
        InvoiceMapper mapper = new InvoiceMapper(itemMapper);

        Invoice invoice = new Invoice();
        setId(invoice, 5L);
        invoice.setInvoiceNumber("INV-2025-000111");
        invoice.setOrderId(20L);
        invoice.setCreatedAt(Instant.now());
        invoice.setCustomerInfo("John Doe");
        invoice.setSellerInfo("TicketLine GmbH");
        invoice.setTotalAmount(120.0);
        invoice.setVatAmount(24.0);
        invoice.setItems(List.of());

        // When
        InvoiceDTO dto = mapper.toDto(invoice);

        // Then
        assertEquals(5L, dto.invoiceId);
        assertEquals("INV-2025-000111", dto.invoiceNumber);
        assertEquals(20L, dto.orderId);
        assertEquals(invoice.getCreatedAt(), dto.createdAt);
        assertEquals("John Doe", dto.customerInfo);
        assertEquals("TicketLine GmbH", dto.sellerInfo);
        assertEquals(120.0, dto.totalAmount);
        assertEquals(24.0, dto.vatAmount);
        assertTrue(dto.items.isEmpty());
    }

    private void setId(Object target, long id) {
        try {
            var field = target.getClass().getDeclaredField("invoiceId");
            field.setAccessible(true);
            field.set(target, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Test
    void toDto_mapsItemsUsingItemMapper() {
        // Given
        InvoiceItemMapper itemMapper = mock(InvoiceItemMapper.class);
        InvoiceMapper mapper = new InvoiceMapper(itemMapper);

        InvoiceItem item1 = new InvoiceItem();
        InvoiceItem item2 = new InvoiceItem();

        Invoice invoice = new Invoice();
        invoice.setItems(List.of(item1, item2));

        InvoiceItemDTO dto1 = new InvoiceItemDTO();
        InvoiceItemDTO dto2 = new InvoiceItemDTO();

        when(itemMapper.toDto(item1)).thenReturn(dto1);
        when(itemMapper.toDto(item2)).thenReturn(dto2);

        // When
        InvoiceDTO dto = mapper.toDto(invoice);

        // Then
        assertEquals(2, dto.items.size());
        assertSame(dto1, dto.items.get(0));
        assertSame(dto2, dto.items.get(1));

        verify(itemMapper).toDto(item1);
        verify(itemMapper).toDto(item2);
    }
}
