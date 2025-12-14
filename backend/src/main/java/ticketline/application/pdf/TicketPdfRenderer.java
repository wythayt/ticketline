package ticketline.application.pdf;

import ticketline.application.pdf.TicketPdfModel;

public interface TicketPdfRenderer {
    byte[] render(TicketPdfModel model);
}
