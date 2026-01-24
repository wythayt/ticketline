package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import ticketline.domain.model.CheckoutSession;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Invoice entity representing a completed purchase.
 *
 * Linked to a checkout session via {@code orderId}.
 * A relation to {@link CheckoutSession} is provided for ownership checks.
 */
@Entity
@Table(name = "invoice")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    /** Public invoice identifier. */
    @NotNull
    @Column(nullable = false, unique = true)
    private String invoiceNumber;

    /** Checkout session id (order id). */
    @NotNull
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    /** Relation to checkout session using the same column as {@code orderId}. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, insertable = false, updatable = false)
    private CheckoutSession checkoutSession;

    /** Invoice creation timestamp. */
    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    /** Total gross amount of the invoice. */
    @PositiveOrZero
    @Column(nullable = false)
    private double totalAmount;

    /** Total VAT amount included in the invoice. */
    @PositiveOrZero
    @Column(nullable = false)
    private double vatAmount;

    /** Customer billing information snapshot. */
    @NotNull
    @Column(nullable = false, length = 2000)
    private String customerInfo;

    /** Seller billing information snapshot. */
    @NotNull
    @Column(nullable = false, length = 2000)
    private String sellerInfo;

    /** Indicates whether the invoice has been cancelled. */
    @Column(nullable = false)
    private boolean isCancelled = false;


    @Column
    private String pdfPath;

    // Invoice 1 --- N InvoiceItem
    /** Line items belonging to this invoice. */
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items = new ArrayList<>();

    /** Required by JPA and application code. */
    public Invoice() {
        // used by JPA and application code
    }


    public Long getInvoiceId() {
        return invoiceId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public Long getOrderId() {
        return orderId;
    }

    public CheckoutSession getCheckoutSession() {
        return checkoutSession;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getVatAmount() {
        return vatAmount;
    }

    public String getCustomerInfo() {
        return customerInfo;
    }

    public String getSellerInfo() {
        return sellerInfo;
    }

    public boolean getIsCancelled() {
        return isCancelled;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setVatAmount(double vatAmount) {
        this.vatAmount = vatAmount;
    }

    public void setCustomerInfo(String customerInfo) {
        this.customerInfo = customerInfo;
    }

    public void setSellerInfo(String sellerInfo) {
        this.sellerInfo = sellerInfo;
    }

    public void setIsCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = (items != null) ? items : new ArrayList<>();
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }
}
