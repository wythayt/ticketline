package ticketline.infrastructure.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.pdf.TicketPdfRenderer;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * OpenPDF implementation of {@link TicketPdfRenderer}.
 *
 * Creates a PDF where each ticket is rendered on a separate page.
 */
@Component
public class OpenPdfTicketRenderer implements TicketPdfRenderer {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 16, Font.BOLD);
    private static final Font LABEL_FONT = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font VALUE_FONT = new Font(Font.HELVETICA, 11);
    private static final Font FOOTER_FONT = new Font(Font.HELVETICA, 9);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Renders all tickets from the given model into a PDF document.
     * Returns an empty byte array when the model contains no tickets.
     *
     * @param model ticket PDF input data (event/performance + list of tickets)
     * @return PDF bytes (or empty array if nothing to render)
     */
    @Override
    public byte[] render(TicketPdfModel model) {
        if (model == null || model.tickets() == null || model.tickets().isEmpty()) {
            return new byte[0];
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A4, 28, 28, 28, 28);
            PdfWriter.getInstance(document, out);
            document.open();

            int total = model.tickets().size();
            int index = 1;

            for (var t : model.tickets()) {

                // Two-column layout: ticket details (left) + QR placeholder (right)
                PdfPTable layout = new PdfPTable(2);
                layout.setWidthPercentage(100);
                layout.setWidths(new float[]{3, 1});

                PdfPTable content = new PdfPTable(1);
                content.setWidthPercentage(100);

                content.addCell(noBorder("Ticket " + index + " of " + total, TITLE_FONT));
                content.addCell(spacer());

                content.addCell(labelValue("Event", safe(model.eventName())));
                content.addCell(labelValue("Date", model.performanceDateTime().format(DATE_FMT)));
                content.addCell(labelValue("Time", model.performanceDateTime().format(TIME_FMT)));
                content.addCell(labelValue("Venue", safe(model.venueName())));

                content.addCell(spacer());

                content.addCell(labelValue("Ticket No.", safe(t.ticketNumber())));
                content.addCell(labelValue("Seat", safe(t.seatOrSector())));
                content.addCell(labelValue("Quantity", String.valueOf(t.quantity())));
                content.addCell(labelValue("Price", formatEur(t.price())));

                content.addCell(spacer());

                content.addCell(noBorder(
                    "Please present this ticket at the entrance.\n" +
                        "Valid only for the specified performance.",
                    FOOTER_FONT
                ));

                PdfPCell qrPlaceholder = new PdfPCell(new Phrase("QR"));
                qrPlaceholder.setBorder(Rectangle.BOX);
                qrPlaceholder.setFixedHeight(120);
                qrPlaceholder.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrPlaceholder.setVerticalAlignment(Element.ALIGN_MIDDLE);

                layout.addCell(wrap(content));
                layout.addCell(qrPlaceholder);

                document.add(layout);

                if (index < total) document.newPage();
                index++;
            }

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ticket PDF", e);
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Formats a monetary amount as EUR with two decimals.
     *
     * @param price amount to format (nullable)
     * @return formatted value, e.g. "12.50 €"
     */
    private String formatEur(BigDecimal price) {
        if (price == null) return "0.00 €";
        return String.format(Locale.US, "%.2f €", price);
    }

    /**
     * Builds a single no-border cell containing "Label: Value".
     *
     * @param label left-side label
     * @param value right-side value
     * @return a formatted PdfPCell
     */
    private PdfPCell labelValue(String label, String value) {
        Phrase p = new Phrase();
        p.add(new Chunk(label + ": ", LABEL_FONT));
        p.add(new Chunk(value == null ? "" : value, VALUE_FONT));

        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    /**
     * Creates a basic no-border cell for plain text.
     *
     * @param text cell text
     * @param font font to use
     * @return a PdfPCell without borders
     */
    private PdfPCell noBorder(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    /**
     * Creates a small vertical spacer row.
     *
     * @return spacer cell
     */
    private PdfPCell spacer() {
        PdfPCell cell = new PdfPCell(new Phrase(" "));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setFixedHeight(8);
        return cell;
    }

    /**
     * Wraps a table into a no-border cell (for nesting).
     *
     * @param table nested table
     * @return wrapper cell
     */
    private PdfPCell wrap(PdfPTable table) {
        PdfPCell cell = new PdfPCell(table);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }
}
