package ticketline.api.dto.invoice;

import java.time.Instant;
import java.util.List;

public record CancellationInvoiceDTO(
    Long cancellationInvoiceId,
    String cancellationInvoiceNumber,

    Long originalInvoiceId,
    String originalInvoiceNumber,

    Instant createdAt,

    double totalRefundAmount,
    double vatRefundAmount,

    String customerInfo,
    String sellerInfo,

    List<CancellationInvoiceItemDTO> items
) {}
