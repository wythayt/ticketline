package ticketline.api.dto.invoice;

public class InvoiceItemDTO {
    public Long id;
    public String itemName;
    public String performanceDate;

    public String venue;
    public String city;

    public String sector;
    public String seat;
    public double priceNet;
    public double priceVat;
    public double priceGross;
}
