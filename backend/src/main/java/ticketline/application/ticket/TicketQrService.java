package ticketline.application.ticket;

import org.springframework.stereotype.Service;
import ticketline.infrastructure.qrCode.QrCodeGenerator;

/**
 * Service responsible for generating QR code images for tickets.
 *
 * Delegates QR code creation to {@link QrCodeGenerator} and
 * wraps low-level errors into application-level exceptions.
 */
@Service
public class TicketQrService {

    private final QrCodeGenerator qrCodeGenerator;

    /**
     * Creates the QR service with the given QR code generator.
     *
     * @param qrCodeGenerator low-level QR code generator
     */
    public TicketQrService(QrCodeGenerator qrCodeGenerator) {
        this.qrCodeGenerator = qrCodeGenerator;
    }

    /**
     * Generates a QR code PNG image for the given text.
     *
     * @param text content to encode into the QR code
     * @return QR code as PNG byte array
     * @throws IllegalStateException if QR generation fails
     */
    public byte[] generateQrPng(String text) {
        try {
            return qrCodeGenerator.toPngBytes(text, 300);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Failed to generate QR for: " + text, e);
        }
    }
}
