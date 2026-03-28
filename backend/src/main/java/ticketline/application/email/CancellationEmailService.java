package ticketline.application.email;

public interface CancellationEmailService {

    /**
     * Sends a cancellation confirmation email with attached cancellation document.
     *
     * @param email             recipient email address
     * @param cancellationPdf  generated cancellation PDF content
     */
    void sendCancellationEmail(
        String email,
        byte[] cancellationPdf
    );
}
