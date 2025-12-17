package ticketline.api.dto.invoice;

import java.time.Instant;
import java.util.List;

public class CancellationInvoiceDTO {

    public Long cancellationInvoiceId;
    public String cancellationInvoiceNumber;

    public Long originalInvoiceId;
    public String originalInvoiceNumber;

    public Instant createdAt;

    public double totalRefundAmount;
    public double vatRefundAmount;

    public String customerInfo;
    public String sellerInfo;

    public List<CancellationInvoiceItemDTO> items;
}
