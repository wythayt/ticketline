package ticketline.api.dto.invoice;

import java.time.Instant;
import java.util.List;

public record InvoiceDTO(
    Long invoiceId,
    String invoiceNumber,
    Long orderId,
    Instant createdAt,
    double totalAmount,
    double vatAmount,
    String customerInfo,
    String sellerInfo,
    List<InvoiceItemDTO> items
) {}
