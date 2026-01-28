package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.api.mapper.InvoiceItemMapper;
import ticketline.domain.model.invoice.InvoiceItem;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InvoiceItemMapper.
 * Ensures correct conversion from InvoiceItem domain entities to API DTOs.
 */
class InvoiceItemMapperTest {

    private final InvoiceItemMapper mapper = new InvoiceItemMapper();

    @Test
    void toDto_mapsAllFieldsCorrectly() {
        // given
        InvoiceItem item = new InvoiceItem();
        setId(item, 1L);

        item.setItemName("Concert Ticket");
        String now = Instant.now().toString();
        item.setPerformanceDate(now);
        item.setVenue("Main Hall");
        item.setCity("Vienna");
        item.setSector("A");
        item.setSeat("12");
        item.setPriceNet(50.0);
        item.setPriceVat(10.0);
        item.setPriceGross(60.0);

        // when
        InvoiceItemDTO dto = mapper.toDto(item);

        // then
        assertEquals(1L, dto.id());
        assertEquals("Concert Ticket", dto.itemName());
        assertEquals(now, dto.performanceDate());
        assertEquals("Main Hall", dto.venue());
        assertEquals("Vienna", dto.city());
        assertEquals("A", dto.sector());
        assertEquals("12", dto.seat());
        assertEquals(50.0, dto.priceNet());
        assertEquals(10.0, dto.priceVat());
        assertEquals(60.0, dto.priceGross());
    }

    @Test
    void toDto_handlesNullValues() {
        // given
        InvoiceItem item = new InvoiceItem();

        // when
        InvoiceItemDTO dto = mapper.toDto(item);

        // then
        assertNull(dto.id());
        assertNull(dto.itemName());
        assertNull(dto.performanceDate());
        assertNull(dto.venue());
        assertNull(dto.city());
        assertNull(dto.sector());
        assertNull(dto.seat());
        assertEquals(0.0, dto.priceNet());
        assertEquals(0.0, dto.priceVat());
        assertEquals(0.0, dto.priceGross());
    }

    private void setId(Object target, long id) {
        try {
            var field = target.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(target, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
