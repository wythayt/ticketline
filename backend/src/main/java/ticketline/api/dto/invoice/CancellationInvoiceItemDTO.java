package ticketline.api.dto.invoice;

public record CancellationInvoiceItemDTO(
    Long id,
    String itemName,
    String performanceDate,
    String venue,
    String city,
    String sector,
    String seat,
    double priceNet,
    double priceVat,
    double priceGross
) {}
