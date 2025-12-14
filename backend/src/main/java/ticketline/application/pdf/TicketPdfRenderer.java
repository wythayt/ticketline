package ticketline.application.pdf;

import ticketline.application.pdf.TicketPdfModel;


/**
 * Renders ticket PDF documents based on a presentation model.
 *
 * This interface defines a contract for converting a {@link TicketPdfModel}
 * into a binary PDF representation. Implementations are responsible only
 * for rendering and must not contain business logic or persistence access.
 */
public interface TicketPdfRenderer {

    /**
     * Renders a ticket PDF document.
     *
     * @param model presentation model containing all ticket data
     * @return rendered PDF content as a byte array
     */
    byte[] render(TicketPdfModel model);
}
