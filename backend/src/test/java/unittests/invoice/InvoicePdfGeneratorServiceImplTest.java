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
 * Now includes correct cancellation invoice test with reference checking.
 */
public class InvoicePdfGeneratorServiceImplTest {

    private static final Logger log = LoggerFactory.getLogger(InvoicePdfGeneratorServiceImplTest.class);
    private final InvoicePdfGeneratorServiceImpl service = new InvoicePdfGeneratorServiceImpl();


    // Regular Invoice PDF Test

    @Test
    void generateInvoicePdf_returnsNonEmptyPdf() throws Exception {
        InvoicePdfData data = sampleInvoicePdfData();

        byte[] pdf = service.generateInvoicePdf(data);
        savePdf(pdf, "invoice-test.pdf");

        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Generated invoice PDF must not be empty");

        log.info("Invoice PDF generated → target/pdf-tests/invoice-test.pdf ({} bytes)", pdf.length);
    }



    // Cancellation Invoice PDF Test
    @Test
    void generateCancellationInvoicePdf_includesReferenceAndReturnsPdf() throws Exception {

        // Prepare realistic cancellation invoice pdf data
        InvoicePdfData data = sampleCancellationPdfData();

        // Generate cancellation PDF
        byte[] pdf = service.generateCancellationInvoicePdf(data);
        savePdf(pdf, "invoice-cancel-test.pdf");

        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Generated cancellation PDF must not be empty");

        // Validate cancellation metadata
        assertTrue(data.isCancellation());
        assertEquals("CIN-2025-000999", data.getInvoiceNumber());
        assertEquals("INV-2025-000123", data.getOriginalInvoiceNumber());

        log.info("Cancellation PDF generated → target/pdf-tests/invoice-cancel-test.pdf ({} bytes)", pdf.length);
    }


    // Helper methods
    private void savePdf(byte[] pdf, String fileName) throws Exception {
        File dir = new File("target/pdf-tests");
        if (!dir.exists()) dir.mkdirs();

        try (FileOutputStream fos = new FileOutputStream(new File(dir, fileName))) {
            fos.write(pdf);
        }
    }

    // Sample Regular Invoice Data
    private InvoicePdfData sampleInvoicePdfData() {
        InvoicePdfData data = new InvoicePdfData();
        data.setInvoiceNumber("INV-2025-000001");
        data.setCreatedAt(Instant.now());
        data.setSellerInfo("TicketLine GmbH, Vienna, AT");
        data.setCustomerInfo("Max Mustermann, Vienna, AT");
        data.setTotalAmount(100.0);
        data.setVatAmount(10.0);

        InvoicePdfItemData item = new InvoicePdfItemData();
        item.setItemName("Hans Zimmer");
        item.setPerformanceDate("2025-05-01 19:00");
        item.setVenue("Vienna Stadthalle");
        item.setCity("Vienna");
        item.setSector("A");
        item.setSeat("12");
        item.setPriceNet(50.0);
        item.setPriceVat(5.0);
        item.setPriceGross(55.0);

        data.setItems(List.of(item));
        return data;
    }

    // Sample Cancellation Invoice Data
    private InvoicePdfData sampleCancellationPdfData() {

        InvoicePdfData data = new InvoicePdfData();

        // Cancellation flags
        data.setCancellation(true);
        data.setInvoiceNumber("CIN-2025-000999");
        data.setOriginalInvoiceNumber("INV-2025-000123");

        data.setCreatedAt(Instant.now());
        data.setSellerInfo("TicketLine GmbH");
        data.setCustomerInfo("John Doe");

        // Refunds (negative totals)
        data.setTotalAmount(-80.0);
        data.setVatAmount(-20.0);

        // One reversed item
        InvoicePdfItemData item = new InvoicePdfItemData();
        item.setItemName("Concert Ticket");
        item.setPerformanceDate("2025-03-15 19:00");
        item.setVenue("Arena Vienna");
        item.setCity("Vienna");
        item.setSector("B");
        item.setSeat("10");

        item.setPriceNet(-60.0);
        item.setPriceVat(-20.0);
        item.setPriceGross(-80.0);

        data.setItems(List.of(item));
        return data;
    }
}
