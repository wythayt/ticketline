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
class InvoiceMapperTest {

    @Test
    void toDto_mapsBasicFieldsCorrectly() {
        // given
        InvoiceItemMapper itemMapper = mock(InvoiceItemMapper.class);
        InvoiceMapper mapper = new InvoiceMapper(itemMapper);

        Instant createdAt = Instant.now();

        Invoice invoice = new Invoice();
        setId(invoice, 5L);
        invoice.setInvoiceNumber("INV-2025-000111");
        invoice.setOrderId(20L);
        invoice.setCreatedAt(createdAt);
        invoice.setCustomerInfo("John Doe");
        invoice.setSellerInfo("TicketLine GmbH");
        invoice.setTotalAmount(120.0);
        invoice.setVatAmount(24.0);
        invoice.setItems(List.of());

        // when
        InvoiceDTO dto = mapper.toDto(invoice);

        // then
        assertEquals(5L, dto.invoiceId());
        assertEquals("INV-2025-000111", dto.invoiceNumber());
        assertEquals(20L, dto.orderId());
        assertEquals(createdAt, dto.createdAt());
        assertEquals("John Doe", dto.customerInfo());
        assertEquals("TicketLine GmbH", dto.sellerInfo());
        assertEquals(120.0, dto.totalAmount());
        assertEquals(24.0, dto.vatAmount());
        assertNotNull(dto.items());
        assertTrue(dto.items().isEmpty());
    }

    @Test
    void toDto_mapsItemsUsingItemMapper() {
        // given
        InvoiceItemMapper itemMapper = mock(InvoiceItemMapper.class);
        InvoiceMapper mapper = new InvoiceMapper(itemMapper);

        InvoiceItem item1 = new InvoiceItem();
        InvoiceItem item2 = new InvoiceItem();

        Invoice invoice = new Invoice();
        invoice.setItems(List.of(item1, item2));

        // record requires full constructor args - values can be null/0 for this test
        InvoiceItemDTO dto1 = new InvoiceItemDTO(
            1L, "Item 1", "01.01.2025 19:00",
            "Venue", "City", "Sector", "Seat",
            10.0, 2.0, 12.0
        );
        InvoiceItemDTO dto2 = new InvoiceItemDTO(
            2L, "Item 2", "02.01.2025 19:00",
            "Venue", "City", "Sector", "Seat",
            20.0, 4.0, 24.0
        );

        when(itemMapper.toDto(item1)).thenReturn(dto1);
        when(itemMapper.toDto(item2)).thenReturn(dto2);

        // when
        InvoiceDTO dto = mapper.toDto(invoice);

        // then
        assertNotNull(dto.items());
        assertEquals(2, dto.items().size());
        assertSame(dto1, dto.items().get(0));
        assertSame(dto2, dto.items().get(1));

        verify(itemMapper).toDto(item1);
        verify(itemMapper).toDto(item2);
        verifyNoMoreInteractions(itemMapper);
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
}
