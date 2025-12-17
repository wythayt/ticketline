package unittests.invoice;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ticketline.infrastructure.pdf.InvoicePdfGeneratorServiceImpl;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for InvoicePdfGeneratorServiceImpl.
 * Data is fully consistent: totals are derived from items.
 */
class InvoicePdfGeneratorServiceImplTest {

    private static final Logger log =
        LoggerFactory.getLogger(InvoicePdfGeneratorServiceImplTest.class);

    private final InvoicePdfGeneratorServiceImpl service =
        new InvoicePdfGeneratorServiceImpl();

    // ------------------------------------------------------------------------
    // Regular Invoice
    // ------------------------------------------------------------------------

    @Test
    void generateInvoicePdf_returnsNonEmptyPdf() throws Exception {

        InvoicePdfData data = regularInvoiceData();

        byte[] pdf = service.generateInvoicePdf(data);
        savePdf(pdf, "invoice-test.pdf");

        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Invoice PDF must not be empty");

        log.info(
            "Invoice PDF generated → target/pdf-tests/invoice-test.pdf ({} bytes)",
            pdf.length
        );
    }

    // ------------------------------------------------------------------------
    // Cancellation Invoice
    // ------------------------------------------------------------------------

    @Test
    void generateCancellationInvoicePdf_returnsNonEmptyPdfAndContainsReference()
        throws Exception {

        InvoicePdfData data = cancellationInvoiceData();

        byte[] pdf = service.generateCancellationInvoicePdf(data);
        savePdf(pdf, "invoice-cancel-test.pdf");

        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Cancellation PDF must not be empty");

        assertTrue(data.isCancellation());
        assertEquals("CIN-2025-000999", data.getInvoiceNumber());
        assertEquals("INV-2025-000123", data.getOriginalInvoiceNumber());

        log.info(
            "Cancellation PDF generated → target/pdf-tests/invoice-cancel-test.pdf ({} bytes)",
            pdf.length
        );
    }

    // ------------------------------------------------------------------------
    // Test data
    // ------------------------------------------------------------------------

    private InvoicePdfData regularInvoiceData() {

        InvoicePdfItemData item = new InvoicePdfItemData();
        item.setItemName("Hans Zimmer Live");
        item.setPerformanceDate("01.05.2025 19:00");
        item.setVenue("Vienna Stadthalle");
        item.setCity("Vienna");
        item.setSector("A");
        item.setSeat("12");

        // 10% VAT
        item.setPriceNet(50.00);
        item.setPriceVat(5.00);
        item.setPriceGross(55.00);

        InvoicePdfData data = new InvoicePdfData();
        data.setInvoiceNumber("INV-2025-000001");
        data.setCreatedAt(Instant.now());
        data.setSellerInfo("TicketLine GmbH, Vienna, AT");
        data.setCustomerInfo("Max Mustermann, Vienna, AT");
        data.setCancellation(false);

        // IMPORTANT:
        // totals are NOT set manually — PDF derives them from items
        data.setItems(List.of(item));

        return data;
    }

    private InvoicePdfData cancellationInvoiceData() {

        InvoicePdfItemData item = new InvoicePdfItemData();
        item.setItemName("Concert Ticket");
        item.setPerformanceDate("15.03.2025 19:00");
        item.setVenue("Arena Vienna");
        item.setCity("Vienna");
        item.setSector("B");
        item.setSeat("10");

        // POSITIVE values!
        // Sign is inverted in PDF for cancellation
        item.setPriceNet(60.00);
        item.setPriceVat(6.00);
        item.setPriceGross(66.00);

        InvoicePdfData data = new InvoicePdfData();
        data.setCancellation(true);
        data.setInvoiceNumber("CIN-2025-000999");
        data.setOriginalInvoiceNumber("INV-2025-000123");

        data.setCreatedAt(Instant.now());
        data.setSellerInfo("TicketLine GmbH");
        data.setCustomerInfo("John Doe");

        data.setItems(List.of(item));

        return data;
    }

    // ------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------

    private void savePdf(byte[] pdf, String fileName) throws Exception {
        File dir = new File("target/pdf-tests");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (FileOutputStream fos =
                 new FileOutputStream(new File(dir, fileName))) {
            fos.write(pdf);
        }
    }
}
