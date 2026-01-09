package unittests.invoice;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.mapper.CancellationInvoiceMapper;
import ticketline.domain.model.invoice.CancellationInvoice;
import ticketline.domain.model.invoice.CancellationInvoiceItem;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CancellationInvoiceMapperTest {

    private final CancellationInvoiceMapper mapper = new CancellationInvoiceMapper();

    @Test
    void toDto_shouldMapAllFieldsCorrectly() {

        // Prepare domain objects
        CancellationInvoice invoice = new CancellationInvoice();
        invoice.setCancellationInvoiceNumber("CIN-2025-000001");
        invoice.setOriginalInvoiceId(42L);
        invoice.setOriginalInvoiceNumber("INV-2025-000010");
        invoice.setCreatedAt(Instant.now());
        invoice.setCustomerInfo("John Doe\nVienna");
        invoice.setSellerInfo("TicketLine GmbH");
        invoice.setTotalRefundAmount(-100.00);
        invoice.setVatRefundAmount(-20.00);

        CancellationInvoiceItem item = new CancellationInvoiceItem();
        item.setItemName("Concert Ticket");
        item.setPerformanceDate("2025-05-01");
        item.setVenue("Stadthalle");
        item.setCity("Vienna");
        item.setSector("A");
        item.setSeat("5");
        item.setPriceNet(-80.00);
        item.setPriceVat(-20.00);
        item.setPriceGross(-100.00);
        item.setCancellationInvoice(invoice);

        invoice.setItems(List.of(item));

        // Execute mapper
        CancellationInvoiceDTO dto = mapper.toDto(invoice);

        // Assertions
        assertThat(dto.cancellationInvoiceNumber()).isEqualTo("CIN-2025-000001");
        assertThat(dto.originalInvoiceId()).isEqualTo(42L);
        assertThat(dto.originalInvoiceNumber()).isEqualTo("INV-2025-000010");
        assertThat(dto.customerInfo()).contains("John Doe");
        assertThat(dto.totalRefundAmount()).isEqualTo(-100.00);
        assertThat(dto.vatRefundAmount()).isEqualTo(-20.00);

        assertThat(dto.items()).hasSize(1);
        var i = dto.items().get(0);

        assertThat(i.itemName()).isEqualTo("Concert Ticket");
        assertThat(i.sector()).isEqualTo("A");
        assertThat(i.seat()).isEqualTo("5");
        assertThat(i.priceGross()).isEqualTo(-100.00);
    }
}
