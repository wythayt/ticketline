package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

/**
 * Invoice line item storing a snapshot of purchased ticket data.
 */
@Entity
@Table(name = "invoice_item")
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Owning invoice. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    /** Display name of the purchased event or performance. */
    @NotNull
    @Column(nullable = false)
    private String itemName;

    /** Performance date/time snapshot. */
    @NotNull
    @Column(nullable = false)
    private String performanceDate;

    /** Venue name snapshot. */
    @NotNull
    @Column(nullable = false)
    private String venue;

    /** City of the venue. */
    @NotNull
    @Column(nullable = false)
    private String city;

    /** Sector or zone identifier. */
    @NotNull
    @Column(nullable = false)
    private String sector;

    /** Seat description or placeholder. */
    @NotNull
    @Column(nullable = false)
    private String seat;

    /** Net price (may be negative for cancellation invoices). */
    @Column(nullable = false)
    private double priceNet;

    /** VAT amount for this item. */
    @Column(nullable = false)
    private double priceVat;

    /** Gross price including VAT. */
    @Column(nullable = false)
    private double priceGross;

    /** Required by JPA and application code. */
    public InvoiceItem() {
        // used by JPA and application code
    }


    public Long getId() {
        return id;
    }

    public Invoice getInvoice() {
        return invoice;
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


    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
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
}
