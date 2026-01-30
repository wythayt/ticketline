package ticketline.application.email;

/**
 * Service for sending purchase confirmation emails.
 */
public interface PurchaseEmailService {

    /**
     * Sends a purchase confirmation email to the user with attached documents.
     *
     * The email always includes a receipt PDF and may optionally include
     * a ticket PDF if it is available.
     *
     * @param email      recipient email address
     * @param receiptPdf generated receipt PDF content
     * @param ticketPdf  generated ticket PDF content
     */
    void sendPurchaseEmail(
        String email,
        byte[] receiptPdf,
        byte[] ticketPdf
    );

}
