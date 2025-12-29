package ticketline.infrastructure.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import ticketline.application.pdf.TicketPdfModel;
import ticketline.application.pdf.TicketPdfRenderer;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * OpenPDF-based implementation of {@link TicketPdfRenderer}.
 *
 * <p>Renders tickets for a single performance into a PDF document.
 * Each ticket is placed on a separate page and contains basic event,
 * seat and pricing information.</p>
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
     * Renders the given ticket model into a PDF document.
     *
     * @param model ticket PDF model containing performance and ticket data
     * @return generated ticket PDF as byte array
     */
    @Override
    public byte[] render(TicketPdfModel model) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);

            document.open();

            int total = model.tickets().size();
            int index = 1;

            for (var t : model.tickets()) {

                // Two-column layout: left = ticket content, right = QR placeholder
                PdfPTable layout = new PdfPTable(2);
                layout.setWidthPercentage(100);
                layout.setWidths(new float[]{3, 1});

                // Left column with ticket information
                PdfPTable content = new PdfPTable(1);
                content.setWidthPercentage(100);

                content.addCell(noBorder("Ticket " + index + " of " + total, TITLE_FONT));
                content.addCell(spacer());

                content.addCell(labelValue("Event", model.eventName()));
                content.addCell(labelValue("Date", model.performanceDateTime().format(DATE_FMT)));
                content.addCell(labelValue("Time", model.performanceDateTime().format(TIME_FMT)));
                content.addCell(labelValue("Venue", model.venueName()));

                content.addCell(spacer());

                content.addCell(labelValue("Seat", t.seatOrSector()));
                content.addCell(labelValue("Quantity", String.valueOf(t.quantity())));
                content.addCell(labelValue("Price", t.price() + " €"));

                content.addCell(spacer());

                content.addCell(noBorder(
                    "Please present this ticket at the entrance.\n" +
                        "Valid only for the specified performance.",
                    FOOTER_FONT
                ));

                // Right column reserved for QR code (placeholder for now)
                PdfPCell qrPlaceholder = new PdfPCell(new Phrase(" "));
                qrPlaceholder.setBorder(Rectangle.BOX);
                qrPlaceholder.setFixedHeight(120);
                qrPlaceholder.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrPlaceholder.setVerticalAlignment(Element.ALIGN_MIDDLE);

                layout.addCell(wrap(content));
                layout.addCell(qrPlaceholder);

                document.add(layout);

                // Start a new page for the next ticket
                if (index < total) {
                    document.newPage();
                }
                index++;
            }

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate ticket PDF", e);
        }
    }

    /**
     * Builds a table cell containing a QR code image.
     *
     * @param qrPngBytes QR code PNG bytes
     * @return a PDF cell with the embedded image (or a placeholder cell on error)
     */
    private PdfPCell buildQrCell(byte[] qrPngBytes) {
        try {
            Image qr = Image.getInstance(qrPngBytes);
            qr.scaleToFit(120, 120);
            qr.setAlignment(Element.ALIGN_CENTER);

            PdfPCell cell = new PdfPCell();
            cell.setBorder(Rectangle.BOX);
            cell.setFixedHeight(140);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.addElement(qr);
            return cell;

        } catch (Exception e) {
            PdfPCell cell = new PdfPCell(new Phrase("QR ERROR"));
            cell.setBorder(Rectangle.BOX);
            cell.setFixedHeight(140);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            return cell;
        }
    }

    /** Creates a label-value cell without borders. */
    private PdfPCell labelValue(String label, String value) {
        Phrase p = new Phrase();
        p.add(new Chunk(label + ": ", LABEL_FONT));
        p.add(new Chunk(value, VALUE_FONT));

        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    /**
     * Creates a borderless cell with custom font.
     *
     * @param text cell text
     * @param font font to use
     * @return PDF cell without borders
     */
    private PdfPCell noBorder(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    /**
     * Creates a small vertical spacer cell.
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
     * Wraps a table inside a borderless cell.
     *
     * @param table inner table
     * @return wrapped table cell
     */
    private PdfPCell wrap(PdfPTable table) {
        PdfPCell cell = new PdfPCell(table);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }
}
