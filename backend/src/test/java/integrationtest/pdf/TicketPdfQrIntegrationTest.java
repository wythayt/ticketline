package integrationtest.pdf;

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
 *
 * QR code encodes the ticket payload directly (JSON), not a scan URL.
 */
class TicketPdfQrGeneratorTest {

    @Test
    void renders_ticket_pdf_with_qr_and_writes_to_target() throws Exception {

        QrCodeGenerator qrGenerator = new QrCodeGenerator();

        // QR payload (JSON) - directly encoded into QR code
        String payloadJson =
            "{"
                + "\"ticketNumber\":\"TICKET-001\","
                + "\"eventTitle\":\"Sample Event\","
                + "\"eventDateTime\":\"2025-05-10T19:30\","
                + "\"venue\":\"Sample Venue\","
                + "\"place\":\"Row 1, Seat 10\""
                + "}";

        byte[] qrPng = qrGenerator.toPngBytes(payloadJson, 300);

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

        OpenPdfTicketRenderer renderer = new OpenPdfTicketRenderer();
        byte[] pdfBytes = renderer.render(model);

        assertThat(pdfBytes).isNotNull();
        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");

        Path dir = Path.of("target", "pdf-tests");
        Files.createDirectories(dir);

        Path pdfPath = dir.resolve("ticket-test.pdf");
        Files.write(pdfPath, pdfBytes);

        System.out.println("Ticket PDF written to: " + pdfPath.toAbsolutePath());
    }

}
