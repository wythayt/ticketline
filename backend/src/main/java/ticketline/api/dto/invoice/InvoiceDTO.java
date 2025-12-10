package ticketline.api.dto.invoice;

import java.time.Instant;
import java.util.List;

public class InvoiceDTO {
    public Long invoiceId;
    public String invoiceNumber;
    public Long orderId;
    public Instant createdAt;
    public double totalAmount;
    public double vatAmount;
    public String customerInfo;
    public String sellerInfo;
    public boolean isCancelled;
    public List<InvoiceItemDTO> items;
}
