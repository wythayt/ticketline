package ticketline.domain.model.invoice;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

/**
 * Represents a cancellation (storno) invoice.
 *
 * A cancellation invoice reverses a previously issued invoice:
 *  - refers to the original invoice
 *  - contains reversed amounts (negative values)
 *  - contains reversed invoice items
 */
@Entity
@Table
public class CancellationInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cancellationInvoiceId;

    @NotNull
    @Column(nullable = false, unique = true)
    private String cancellationInvoiceNumber;

    @NotNull
    @Column(nullable = false)
    private Long originalInvoiceId; // FK to Invoice

    @NotNull
    @Column(nullable = false)
    private String originalInvoiceNumber;

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    @NotNull
    @Column(nullable = false)
    private String customerInfo;

    @NotNull
    @Column(nullable = false)
    private String sellerInfo;

    @Column(nullable = false)
    private double totalRefundAmount; // NEGATIVE sum of gross

    @Column(nullable = false)
    private double vatRefundAmount;   // NEGATIVE sum of VAT

    // CancellationInvoice 1 --- N CancellationInvoiceItem
    @OneToMany(mappedBy = "cancellationInvoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CancellationInvoiceItem> items;


    @Column
    private String pdfPath;


    public Long getCancellationInvoiceId() {
        return cancellationInvoiceId;
    }

    public String getCancellationInvoiceNumber() {
        return cancellationInvoiceNumber;
    }

    public Long getOriginalInvoiceId() {
        return originalInvoiceId;
    }

    public String getOriginalInvoiceNumber() {
        return originalInvoiceNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCustomerInfo() {
        return customerInfo;
    }

    public String getSellerInfo() {
        return sellerInfo;
    }

    public double getTotalRefundAmount() {
        return totalRefundAmount;
    }

    public double getVatRefundAmount() {
        return vatRefundAmount;
    }

    public List<CancellationInvoiceItem> getItems() {
        return items;
    }

    public String getPdfPath() {
        return pdfPath;
    }


    public void setCancellationInvoiceNumber(String cancellationInvoiceNumber) {
        this.cancellationInvoiceNumber = cancellationInvoiceNumber;
    }

    public void setOriginalInvoiceId(Long originalInvoiceId) {
        this.originalInvoiceId = originalInvoiceId;
    }

    public void setOriginalInvoiceNumber(String originalInvoiceNumber) {
        this.originalInvoiceNumber = originalInvoiceNumber;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setCustomerInfo(String customerInfo) {
        this.customerInfo = customerInfo;
    }

    public void setSellerInfo(String sellerInfo) {
        this.sellerInfo = sellerInfo;
    }

    public void setTotalRefundAmount(double totalRefundAmount) {
        this.totalRefundAmount = totalRefundAmount;
    }

    public void setVatRefundAmount(double vatRefundAmount) {
        this.vatRefundAmount = vatRefundAmount;
    }

    public void setItems(List<CancellationInvoiceItem> items) {
        this.items = items;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }
}
