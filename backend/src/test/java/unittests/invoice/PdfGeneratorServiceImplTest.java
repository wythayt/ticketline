package unittests.invoice;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ticketline.infrastructure.pdf.PdfGeneratorServiceImpl;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PdfGeneratorServiceImpl.
 *
 * Ensures that PDF generation:
 *  - returns a non-empty byte array
 *  - does not throw exceptions
 *  - produces output that can be manually inspected
 *
 * Generated PDF files are written to: target/pdf-tests/
 */
public class PdfGeneratorServiceImplTest {

    private static final Logger log = LoggerFactory.getLogger(PdfGeneratorServiceImplTest.class);
    private final PdfGeneratorServiceImpl service = new PdfGeneratorServiceImpl();

    @Test
    void generateInvoicePdf_returnsNonEmptyPdf() throws Exception {
        InvoicePdfData data = samplePdfData();

        // When
        byte[] pdf = service.generateInvoicePdf(data);

        // Save PDF for manual verification
        savePdf(pdf, "invoice-test.pdf");

        // Then
        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Generated PDF should not be empty");

        log.info("Invoice PDF generated → target/pdf-tests/invoice-test.pdf ({} bytes)", pdf.length);
    }

    @Test
    void generateCancellationInvoicePdf_returnsNonEmptyPdf() throws Exception {
        InvoicePdfData data = samplePdfData();

        // When
        byte[] pdf = service.generateCancellationInvoicePdf(data);

        // Save PDF for manual verification
        savePdf(pdf, "invoice-cancel-test.pdf");

        // Then
        assertNotNull(pdf);
        assertTrue(pdf.length > 100, "Generated PDF should not be empty");

        log.info("Cancellation PDF generated → target/pdf-tests/invoice-cancel-test.pdf ({} bytes)", pdf.length);
    }

    /**
     * Saves a PDF file into /target/pdf-tests/ for easy manual inspection.
     */
    private void savePdf(byte[] pdf, String fileName) throws Exception {
        File dir = new File("target/pdf-tests");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(new File(dir, fileName))) {
            fos.write(pdf);
        }
    }

    /**
     * Helper method to build sample invoice data for PDF generation tests.
     */
    private InvoicePdfData samplePdfData() {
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
}
