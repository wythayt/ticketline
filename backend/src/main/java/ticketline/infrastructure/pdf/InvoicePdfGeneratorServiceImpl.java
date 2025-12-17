package ticketline.infrastructure.pdf;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;
import ticketline.application.invoice.InvoicePdfGeneratorService;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfGeneratorServiceImpl implements InvoicePdfGeneratorService {

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Override
    public byte[] generateInvoicePdf(InvoicePdfData data) {
        return generatePdf(data, false);
    }

    @Override
    public byte[] generateCancellationInvoicePdf(InvoicePdfData data) {
        return generatePdf(data, true);
    }

    private byte[] generatePdf(InvoicePdfData data, boolean isCancellation) {

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Document doc = new Document(PageSize.A4, 28, 28, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            // ------------------------------------------------------------------
            // Fonts
            // ------------------------------------------------------------------
            Font titleFont = new Font(Font.HELVETICA, 28, Font.BOLD);
            Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD);
            Font bold = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 11);
            Font sellerCustomerFont = new Font(Font.HELVETICA, 12);
            Font smallGray = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(136, 136, 136));
            Font footerFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(120, 120, 120));

            // ------------------------------------------------------------------
            // Title
            // ------------------------------------------------------------------
            Paragraph title = new Paragraph("Ticketline 4.0", titleFont);
            title.setSpacingAfter(10);
            doc.add(title);

            // ------------------------------------------------------------------
            // Header
            // ------------------------------------------------------------------
            PdfPTable headerTable = new PdfPTable(new float[]{70, 30});
            headerTable.setWidthPercentage(100);

            PdfPCell invoiceCell = new PdfPCell(new Phrase(
                (isCancellation ? "Cancellation Invoice: " : "Invoice: ") + data.getInvoiceNumber(),
                headerFont
            ));
            invoiceCell.setBorder(Rectangle.NO_BORDER);

            PdfPCell dateCell = new PdfPCell(new Phrase(
                "Date: " + DATE_FORMAT.format(
                    data.getCreatedAt().atZone(ZoneId.systemDefault())
                ),
                normal
            ));
            dateCell.setBorder(Rectangle.NO_BORDER);
            dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            headerTable.addCell(invoiceCell);
            headerTable.addCell(dateCell);
            headerTable.setSpacingAfter(10);
            doc.add(headerTable);

            doc.add(new Paragraph(
                "This is not a ticket. This document cannot be used for entry.",
                smallGray
            ));
            doc.add(Chunk.NEWLINE);

            // ------------------------------------------------------------------
            // Seller / Customer
            // ------------------------------------------------------------------
            doc.add(new Paragraph("Seller: " + data.getSellerInfo(), sellerCustomerFont));
            doc.add(new Paragraph("Customer: " + data.getCustomerInfo(), sellerCustomerFont));
            doc.add(Chunk.NEWLINE);

            // ------------------------------------------------------------------
            // CALCULATE TOTALS (SOURCE OF TRUTH = ITEMS)
            // ------------------------------------------------------------------
            double netTotal = data.getItems().stream()
                .mapToDouble(InvoicePdfItemData::getPriceNet)
                .sum();

            double vatTotal = data.getItems().stream()
                .mapToDouble(InvoicePdfItemData::getPriceVat)
                .sum();

            double grossTotal = data.getItems().stream()
                .mapToDouble(InvoicePdfItemData::getPriceGross)
                .sum();

            if (isCancellation) {
                netTotal = -netTotal;
                vatTotal = -vatTotal;
                grossTotal = -grossTotal;
            }

            // ------------------------------------------------------------------
            // Items table
            // ------------------------------------------------------------------
            doc.add(new Paragraph("Items:", headerFont));

            PdfPTable table = new PdfPTable(new float[]{110, 100, 150, 40, 55, 55});
            table.setWidthPercentage(100);

            addHeaderCell(table, "Item", bold);
            addHeaderCell(table, "Date", bold);
            addHeaderCell(table, "Location", bold);
            addHeaderCell(table, "Seat", bold);
            addHeaderCell(table, "Net", bold);
            addHeaderCell(table, "Gross", bold);

            for (InvoicePdfItemData item : data.getItems()) {

                double net = item.getPriceNet();
                double gross = item.getPriceGross();

                if (isCancellation) {
                    net = -net;
                    gross = -gross;
                }

                table.addCell(new Phrase(item.getItemName(), normal));
                table.addCell(new Phrase(item.getPerformanceDate(), normal));
                table.addCell(new Phrase(item.getVenue() + ", " + item.getCity(), normal));
                table.addCell(new Phrase(item.getSector() + " " + item.getSeat(), normal));
                table.addCell(new Phrase(String.format("%.2f €", net), normal));
                table.addCell(new Phrase(String.format("%.2f €", gross), normal));
            }

            table.setSpacingAfter(15);
            doc.add(table);

            // ------------------------------------------------------------------
            // Totals
            // ------------------------------------------------------------------
            doc.add(createTwoColumn(
                "Ticket Price (Net)",
                String.format("%.2f €", netTotal),
                bold,
                normal
            ));

            doc.add(createTwoColumn(
                "incl. VAT 10%",
                String.format("%.2f €", vatTotal),
                bold,
                normal
            ));

            doc.add(new Paragraph(
                "VAT rate applied to cultural events according to Austrian tax law",
                smallGray
            ));

            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lc = new PdfPCell();
            lc.setBorderWidthTop(1);
            lc.setBorder(Rectangle.NO_BORDER);
            lc.setFixedHeight(8);
            line.addCell(lc);
            doc.add(line);

            doc.add(createTwoColumn(
                "Total Amount",
                String.format("%.2f €", grossTotal),
                bold,
                bold
            ));

            doc.add(Chunk.NEWLINE);

            // ------------------------------------------------------------------
            // Cancellation reference
            // ------------------------------------------------------------------
            if (isCancellation && data.getOriginalInvoiceNumber() != null) {
                Paragraph ref = new Paragraph(
                    "Reference to original invoice: " + data.getOriginalInvoiceNumber(),
                    normal
                );
                ref.setSpacingAfter(12);
                doc.add(ref);
            }

            // ------------------------------------------------------------------
            // Footer
            // ------------------------------------------------------------------
            PdfPTable footer = new PdfPTable(new float[]{70, 30});
            footer.setWidthPercentage(100);

            PdfPCell left = new PdfPCell(new Phrase(
                isCancellation
                    ? "This cancellation invoice was generated electronically and is valid without signature."
                    : "This invoice was generated electronically and is valid without signature.",
                footerFont
            ));
            left.setBorder(Rectangle.NO_BORDER);

            PdfPCell right = new PdfPCell(new Phrase("Vienna, Austria", footerFont));
            right.setBorder(Rectangle.NO_BORDER);
            right.setHorizontalAlignment(Element.ALIGN_RIGHT);

            footer.addCell(left);
            footer.addCell(right);
            doc.add(footer);

            doc.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating invoice PDF", e);
        }
    }

    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(240, 240, 240));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private PdfPTable createTwoColumn(
        String leftLabel,
        String rightValue,
        Font leftFont,
        Font rightFont
    ) {
        PdfPTable t = new PdfPTable(new float[]{70, 30});
        t.setWidthPercentage(100);

        PdfPCell c1 = new PdfPCell(new Phrase(leftLabel, leftFont));
        PdfPCell c2 = new PdfPCell(new Phrase(rightValue, rightFont));
        c1.setBorder(Rectangle.NO_BORDER);
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);

        t.addCell(c1);
        t.addCell(c2);
        return t;
    }
}
