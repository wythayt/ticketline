package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Represents a single ticket or line item within an invoice.
 *
 * Each InvoiceItem stores a snapshot of all relevant information about the purchased
 * event performance at the moment of purchase. This ensures that changes to the
 * original Performance entity (such as updated date, venue, price, etc.) do not
 * affect already issued invoices.
 *
 * Stored information includes:
 * - event name
 * - performance date/time
 * - venue and city
 * - sector and seat details
 * - price breakdown (net / VAT / gross)
 *
 * Multiple InvoiceItem entries can belong to the same Invoice (many-to-one).
 */

@Entity
@Table
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // many-to-one with Invoice
    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @NotNull
    @Column(nullable = false)
    private String itemName;  // name of the event or ticket description

    @NotNull
    @Column(nullable = false)
    private String performanceDate; // immutable: reflects the date of the performance at purchase time

    @NotNull
    @Column(nullable = false)
    private String venue; // immutable: venue of the performance at purchase time

    @NotNull
    @Column(nullable = false)
    private String city; // immutable: city of the performance

    @NotNull
    @Column(nullable = false)
    private String sector;

    @NotNull
    @Column(nullable = false)
    private String seat;

    @Positive
    @Column(nullable = false)
    private double priceNet;

    @Positive
    @Column(nullable = false)
    private double priceVat;

    @Positive
    @Column(nullable = false)
    private double priceGross;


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
