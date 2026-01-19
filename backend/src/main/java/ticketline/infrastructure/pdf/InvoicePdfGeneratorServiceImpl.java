package ticketline.infrastructure.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;
import ticketline.application.invoice.InvoicePdfGeneratorService;
import ticketline.infrastructure.pdf.dto.InvoicePdfData;
import ticketline.infrastructure.pdf.dto.InvoicePdfItemData;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates invoice and cancellation invoice PDFs using OpenPDF.
 *
 * Fixes:
 * - consistent left alignment for text blocks
 * - spacing around "Items" title
 * - numeric columns right aligned
 * - totals always calculated from items
 * - defensive minus-sign enforcement for cancellation PDFs
 */
@Service
public class InvoicePdfGeneratorServiceImpl implements InvoicePdfGeneratorService {

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final ZoneId ZONE = ZoneId.systemDefault();

    private static final Color HEADER_BG = new Color(240, 240, 240);
    private static final Color BORDER = new Color(210, 210, 210);
    private static final Color SMALL_GRAY = new Color(136, 136, 136);
    private static final Color FOOTER_GRAY = new Color(120, 120, 120);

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

            // Fonts
            Font titleFont = new Font(Font.HELVETICA, 28, Font.BOLD);
            Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD);
            Font bold = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 11);
            Font partyFont = new Font(Font.HELVETICA, 12);
            Font smallGray = new Font(Font.HELVETICA, 9, Font.NORMAL, SMALL_GRAY);
            Font footerFont = new Font(Font.HELVETICA, 9, Font.NORMAL, FOOTER_GRAY);

            // Title
            Paragraph title = new Paragraph("Ticketline 4.0", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            title.setSpacingAfter(10);
            doc.add(title);

            // Header: invoice number and date
            PdfPTable headerTable = new PdfPTable(new float[]{70, 30});
            headerTable.setWidthPercentage(100);

            String invoiceNo = safe(data != null ? data.getInvoiceNumber() : null);
            String leftTitle = (isCancellation ? "Cancellation Invoice: " : "Invoice: ") + invoiceNo;

            PdfPCell invoiceCell = new PdfPCell(new Phrase(leftTitle, headerFont));
            invoiceCell.setBorder(Rectangle.NO_BORDER);
            invoiceCell.setHorizontalAlignment(Element.ALIGN_LEFT);

            String createdAt = (data == null || data.getCreatedAt() == null)
                ? "-"
                : DATE_FORMAT.format(data.getCreatedAt().atZone(ZONE));

            PdfPCell dateCell = new PdfPCell(new Phrase("Date: " + createdAt, normal));
            dateCell.setBorder(Rectangle.NO_BORDER);
            dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            headerTable.addCell(invoiceCell);
            headerTable.addCell(dateCell);
            headerTable.setSpacingAfter(10);
            doc.add(headerTable);

            // Disclaimer
            Paragraph disclaimer = new Paragraph(
                "This is not a ticket. This document cannot be used for entry.",
                smallGray
            );
            disclaimer.setAlignment(Element.ALIGN_LEFT);
            disclaimer.setSpacingAfter(14);
            doc.add(disclaimer);

            // Parties
            Paragraph seller = new Paragraph("Seller: " + safe(data != null ? data.getSellerInfo() : null), partyFont);
            seller.setAlignment(Element.ALIGN_LEFT);
            seller.setSpacingAfter(2);
            doc.add(seller);

            Paragraph customer = new Paragraph("Customer: " + safe(data != null ? data.getCustomerInfo() : null), partyFont);
            customer.setAlignment(Element.ALIGN_LEFT);
            customer.setSpacingAfter(16);
            doc.add(customer);

            List<InvoicePdfItemData> items = (data == null || data.getItems() == null) ? List.of() : data.getItems();

            // Defensive sign enforcement for cancellation: if upstream accidentally sends positives,
            // we still print negative amounts for cancellation PDFs.
            if (isCancellation) {
                items = items.stream().map(this::forceNegativeCopy).toList();
            }

            Totals totals = sumTotals(items);

            List<InvoicePdfItemData> ticketItems = items.stream()
                .filter(i -> !"-".equals(safe(i.getPerformanceDate()))
                    && !"Merch".equalsIgnoreCase(safe(i.getVenue()))
                    && !"Rewards".equalsIgnoreCase(safe(i.getVenue())))
                .toList();
            List<InvoicePdfItemData> merchItems = items.stream()
                .filter(i -> "Merch".equalsIgnoreCase(safe(i.getVenue())))
                .toList();
            List<InvoicePdfItemData> rewardItems = items.stream()
                .filter(i -> "Rewards".equalsIgnoreCase(safe(i.getVenue())))
                .toList();
            List<InvoicePdfItemData> discountItems = items.stream()
                .filter(i -> "Discount".equalsIgnoreCase(safe(i.getSector())))
                .toList();

            addTicketsSection(doc, ticketItems, headerFont, bold, normal);
            addMerchSection(doc, merchItems, headerFont, bold, normal);
            addRewardsSection(doc, rewardItems, headerFont, bold, normal);
            addDiscountSection(doc, discountItems, headerFont, bold, normal);

            // Totals section
            doc.add(twoColumnLine(
                isCancellation ? "Refund (Net)" : "Subtotal (Net)",
                formatEur(totals.net),
                bold, normal
            ));

            doc.add(twoColumnLine(
                isCancellation ? "VAT Refund" : "VAT Total",
                formatEur(totals.vat),
                bold, normal
            ));

            Paragraph vatNote = new Paragraph(
                "VAT rates may include 10% (tickets) and 20% (merch) according to Austrian tax law",
                smallGray
            );
            vatNote.setAlignment(Element.ALIGN_LEFT);
            vatNote.setSpacingAfter(10);
            doc.add(vatNote);

            // Divider
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lc = new PdfPCell();
            lc.setBorder(Rectangle.NO_BORDER);
            lc.setBorderWidthTop(1);
            lc.setBorderColorTop(BORDER);
            lc.setFixedHeight(8);
            line.addCell(lc);
            doc.add(line);

            doc.add(twoColumnLine(
                isCancellation ? "Total Refund Amount" : "Total Amount",
                formatEur(totals.gross),
                bold, bold
            ));

            doc.add(Chunk.NEWLINE);

            // Reference to original invoice for cancellation
            if (isCancellation) {
                String refNo = safe(data != null ? data.getOriginalInvoiceNumber() : null);
                if (!"-".equals(refNo)) {
                    Paragraph ref = new Paragraph("Reference to original invoice: " + refNo, normal);
                    ref.setAlignment(Element.ALIGN_LEFT);
                    ref.setSpacingAfter(12);
                    doc.add(ref);
                }
            }

            // Footer
            PdfPTable footer = new PdfPTable(new float[]{70, 30});
            footer.setWidthPercentage(100);

            String footerText = isCancellation
                ? "This cancellation invoice was generated electronically and is valid without signature."
                : "This invoice was generated electronically and is valid without signature.";

            PdfPCell left = new PdfPCell(new Phrase(footerText, footerFont));
            left.setBorder(Rectangle.NO_BORDER);
            left.setHorizontalAlignment(Element.ALIGN_LEFT);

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

    private void addHeaderCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(HEADER_BG);
        cell.setBorderColor(BORDER);
        cell.setPadding(7);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER);
        cell.setPadding(7);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_TOP);
        table.addCell(cell);
    }

    private PdfPTable twoColumnLine(String leftLabel, String rightValue, Font leftFont, Font rightFont) {
        PdfPTable t = new PdfPTable(new float[]{70, 30});
        t.setWidthPercentage(100);

        PdfPCell c1 = new PdfPCell(new Phrase(leftLabel, leftFont));
        c1.setBorder(Rectangle.NO_BORDER);
        c1.setHorizontalAlignment(Element.ALIGN_LEFT);

        PdfPCell c2 = new PdfPCell(new Phrase(rightValue, rightFont));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);

        t.addCell(c1);
        t.addCell(c2);
        return t;
    }

    private static String safe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    private static String formatEur(double v) {
        BigDecimal bd = BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
        return bd.toPlainString() + " €";
    }

    private static Totals sumTotals(List<InvoicePdfItemData> items) {
        double sumGross = items.stream().mapToDouble(InvoicePdfItemData::getPriceGross).sum();
        double sumVat = items.stream().mapToDouble(InvoicePdfItemData::getPriceVat).sum();
        double sumNet = items.stream().mapToDouble(InvoicePdfItemData::getPriceNet).sum();
        return new Totals(round2(sumNet), round2(sumVat), round2(sumGross));
    }

    private void addTicketsSection(Document doc,
                                   List<InvoicePdfItemData> items,
                                   Font headerFont,
                                   Font bold,
                                   Font normal) throws DocumentException {
        if (items.isEmpty()) {
            return;
        }

        Paragraph itemsTitle = new Paragraph("Tickets", headerFont);
        itemsTitle.setAlignment(Element.ALIGN_LEFT);
        itemsTitle.setSpacingBefore(6);
        itemsTitle.setSpacingAfter(8);
        doc.add(itemsTitle);

        PdfPTable table = new PdfPTable(new float[]{110, 100, 150, 40, 55, 55});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        addHeaderCell(table, "Item", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Date", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Location", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Seat", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Net", bold, Element.ALIGN_RIGHT);
        addHeaderCell(table, "Gross", bold, Element.ALIGN_RIGHT);

        for (InvoicePdfItemData item : items) {
            addBodyCell(table, safe(item.getItemName()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, safe(item.getPerformanceDate()), normal, Element.ALIGN_LEFT);

            String location = safe(item.getVenue()) + ", " + safe(item.getCity());
            addBodyCell(table, location, normal, Element.ALIGN_LEFT);

            String seat = (safe(item.getSector()) + " " + safe(item.getSeat())).trim();
            addBodyCell(table, seat, normal, Element.ALIGN_LEFT);

            addBodyCell(table, formatEur(item.getPriceNet()), normal, Element.ALIGN_RIGHT);
            addBodyCell(table, formatEur(item.getPriceGross()), normal, Element.ALIGN_RIGHT);
        }

        table.setSpacingAfter(14);
        doc.add(table);
    }

    private void addMerchSection(Document doc,
                                 List<InvoicePdfItemData> items,
                                 Font headerFont,
                                 Font bold,
                                 Font normal) throws DocumentException {
        if (items.isEmpty()) {
            return;
        }

        Paragraph itemsTitle = new Paragraph("Merch", headerFont);
        itemsTitle.setAlignment(Element.ALIGN_LEFT);
        itemsTitle.setSpacingBefore(6);
        itemsTitle.setSpacingAfter(8);
        doc.add(itemsTitle);

        PdfPTable table = new PdfPTable(new float[]{220, 80, 80, 80});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        addHeaderCell(table, "Item", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Qty", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Net", bold, Element.ALIGN_RIGHT);
        addHeaderCell(table, "Gross", bold, Element.ALIGN_RIGHT);

        for (InvoicePdfItemData item : items) {
            addBodyCell(table, safe(item.getItemName()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, safe(item.getSeat()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, formatEur(item.getPriceNet()), normal, Element.ALIGN_RIGHT);
            addBodyCell(table, formatEur(item.getPriceGross()), normal, Element.ALIGN_RIGHT);
        }

        table.setSpacingAfter(14);
        doc.add(table);
    }

    private void addRewardsSection(Document doc,
                                   List<InvoicePdfItemData> items,
                                   Font headerFont,
                                   Font bold,
                                   Font normal) throws DocumentException {
        if (items.isEmpty()) {
            return;
        }

        Paragraph itemsTitle = new Paragraph("Rewards", headerFont);
        itemsTitle.setAlignment(Element.ALIGN_LEFT);
        itemsTitle.setSpacingBefore(6);
        itemsTitle.setSpacingAfter(8);
        doc.add(itemsTitle);

        PdfPTable table = new PdfPTable(new float[]{220, 160, 80});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        addHeaderCell(table, "Item", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Points", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Amount", bold, Element.ALIGN_RIGHT);

        for (InvoicePdfItemData item : items) {
            addBodyCell(table, safe(item.getItemName()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, safe(item.getSeat()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, formatEur(item.getPriceGross()), normal, Element.ALIGN_RIGHT);
        }

        table.setSpacingAfter(14);
        doc.add(table);
    }

    private void addDiscountSection(Document doc,
                                    List<InvoicePdfItemData> items,
                                    Font headerFont,
                                    Font bold,
                                    Font normal) throws DocumentException {
        if (items.isEmpty()) {
            return;
        }

        Paragraph itemsTitle = new Paragraph("Discounts", headerFont);
        itemsTitle.setAlignment(Element.ALIGN_LEFT);
        itemsTitle.setSpacingBefore(6);
        itemsTitle.setSpacingAfter(8);
        doc.add(itemsTitle);

        PdfPTable table = new PdfPTable(new float[]{260, 80});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        addHeaderCell(table, "Item", bold, Element.ALIGN_LEFT);
        addHeaderCell(table, "Amount", bold, Element.ALIGN_RIGHT);

        for (InvoicePdfItemData item : items) {
            addBodyCell(table, safe(item.getItemName()), normal, Element.ALIGN_LEFT);
            addBodyCell(table, formatEur(item.getPriceGross()), normal, Element.ALIGN_RIGHT);
        }

        table.setSpacingAfter(14);
        doc.add(table);
    }

    private static double round2(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private InvoicePdfItemData forceNegativeCopy(InvoicePdfItemData src) {
        if (src == null) return null;

        InvoicePdfItemData dst = new InvoicePdfItemData();
        dst.setItemName(src.getItemName());
        dst.setPerformanceDate(src.getPerformanceDate());
        dst.setVenue(src.getVenue());
        dst.setCity(src.getCity());
        dst.setSector(src.getSector());
        dst.setSeat(src.getSeat());

        // Force negative for cancellation view
        dst.setPriceNet(-Math.abs(src.getPriceNet()));
        dst.setPriceVat(-Math.abs(src.getPriceVat()));
        dst.setPriceGross(-Math.abs(src.getPriceGross()));

        return dst;
    }

    private record Totals(double net, double vat, double gross) {}
}
