package integrationtest.ticket;

import org.junit.jupiter.api.Test;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.infrastructure.pdf.OpenPdfTicketRenderer;
import ticketline.infrastructure.qrCode.QrCodeGenerator;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration smoke test for ticket PDF rendering.
 *
 * Generates a real ticket PDF with an embedded QR code
 * and writes it to target/pdf-tests for manual inspection.
 */
class TicketPdfQrIntegrationTest {

    @Test
    void renders_ticket_pdf_with_qr_and_writes_to_target() throws Exception {

        // 1) Generate real QR code
        QrCodeGenerator qrGenerator = new QrCodeGenerator();
        byte[] qrPng = qrGenerator.toPngBytes(
            "{\"ticketId\":1,\"performanceId\":10}",
            280
        );

        assertThat(qrPng).isNotEmpty();

        // 2) Build PDF model
        TicketPdfModel model = new TicketPdfModel(
            "Sample Event",
            LocalDateTime.of(2025, 5, 10, 19, 30),
            "Sample Venue",
            List.of(new TicketPdfModel.TicketLine(
                "TICKET-001",
                "Row 1, Seat 10",
                1,
                BigDecimal.valueOf(49.90),
                qrPng
            ))
        );

        // 3) Render PDF
        OpenPdfTicketRenderer renderer = new OpenPdfTicketRenderer();
        byte[] pdfBytes = renderer.render(model);

        // 4) Basic sanity checks
        assertThat(pdfBytes).isNotNull();
        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");

        // 5) Write PDF to target/pdf-tests
        Path dir = Path.of("target", "pdf-tests");
        Files.createDirectories(dir);

        Path pdfPath = dir.resolve("ticket-test.pdf");
        Files.write(pdfPath, pdfBytes);

        System.out.println(
            "Ticket PDF written to: " + pdfPath.toAbsolutePath()
        );
    }
}
