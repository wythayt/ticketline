package ticketline.application.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.infrastructure.qrCode.QrCodeGenerator;

/**
 * Application service responsible for generating QR codes for tickets.
 *
 * Serializes QR payloads to JSON and delegates QR image generation
 * to the infrastructure QR generator.
 */
@Service
public class TicketQrService {

    private final ObjectMapper objectMapper;
    private final QrCodeGenerator generator;

    /**
     * Creates the service with required dependencies.
     *
     * @param objectMapper JSON serializer
     * @param generator    QR code generator
     */
    public TicketQrService(
        ObjectMapper objectMapper,
        QrCodeGenerator generator
    ) {
        this.objectMapper = objectMapper;
        this.generator = generator;
    }

    /**
     * Generates a QR code PNG for the given ticket payload.
     *
     * @param payload QR payload to encode
     * @return PNG bytes representing the QR code
     * @throws IllegalStateException if serialization or QR generation fails
     */
    public byte[] generateQrPng(TicketQrPayloadDto payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            return generator.toPngBytes(json, 280);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize QR payload", e);
        }
    }
}
