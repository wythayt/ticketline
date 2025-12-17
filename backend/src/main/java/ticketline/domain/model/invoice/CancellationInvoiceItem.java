package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table
public class CancellationInvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private String itemName;

    @NotNull
    @Column(nullable = false)
    private String performanceDate;

    @NotNull
    @Column(nullable = false)
    private String venue;

    @NotNull
    @Column(nullable = false)
    private String city;

    @NotNull
    @Column(nullable = false)
    private String sector;

    @NotNull
    @Column(nullable = false)
    private String seat;

    // reversed (= negative) amounts
    @Column(nullable = false)
    private double priceNet;

    @Column(nullable = false)
    private double priceVat;

    @Column(nullable = false)
    private double priceGross;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancellation_invoice_id", nullable = false)
    private CancellationInvoice cancellationInvoice;



    public Long getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public String getPerformanceDate() {
        return performanceDate;
    }

    public String getVenue() {
        return venue;
    }

    public String getCity() {
        return city;
    }

    public String getSector() {
        return sector;
    }

    public String getSeat() {
        return seat;
    }

    public double getPriceNet() {
        return priceNet;
    }

    public double getPriceVat() {
        return priceVat;
    }

    public double getPriceGross() {
        return priceGross;
    }

    public CancellationInvoice getCancellationInvoice() {
        return cancellationInvoice;
    }


    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setPerformanceDate(String performanceDate) {
        this.performanceDate = performanceDate;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public void setSeat(String seat) {
        this.seat = seat;
    }

    public void setPriceNet(double priceNet) {
        this.priceNet = priceNet;
    }

    public void setPriceVat(double priceVat) {
        this.priceVat = priceVat;
    }

    public void setPriceGross(double priceGross) {
        this.priceGross = priceGross;
    }

    public void setCancellationInvoice(CancellationInvoice cancellationInvoice) {
        this.cancellationInvoice = cancellationInvoice;
    }
}
