package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.List;

/**
 * Represents an invoice generated for a completed purchase.
 *
 * This entity contains all legally required invoice metadata such as:
 * - unique invoice number
 * - customer and seller billing information
 * - purchase date
 * - VAT and total amounts
 *
 * An invoice may contain multiple invoice items (tickets) purchased
 * within the same order. The invoice is linked to the corresponding
 * cart/order via orderId
 */
@Entity
@Table
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId; //for the database

    @NotNull
    @Column(nullable = false, unique = true)
    private String invoiceNumber; //Legal account number

    @NotNull
    @Column(nullable = false)
    private Long orderId; // FK to Cart

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    @Positive
    @Column(nullable = false)
    private double totalAmount;

    @Positive
    @Column(nullable = false)
    private double vatAmount;  //tax

    @NotNull
    @Column(nullable = false)
    private String customerInfo;

    @NotNull
    @Column(nullable = false)
    private String sellerInfo;

    private boolean isCancelled = false;


    @Column
    private String pdfPath;

    // Invoice 1 --- N InvoiceItem
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items;


    public Long getInvoiceId() {
        return invoiceId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public Long getOrderId() {
        return orderId;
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
        this.items = items;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }
}
