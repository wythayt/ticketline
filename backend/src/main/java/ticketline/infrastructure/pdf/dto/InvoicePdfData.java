package ticketline.infrastructure.pdf.dto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Internal DTO used only by PDF generation logic.
 * Contains all data required to build a complete invoice PDF.
 */
public class InvoicePdfData {

    private String invoiceNumber;
    private Instant createdAt;
    private String sellerInfo;
    private String customerInfo;
    private double totalAmount;
    private double vatAmount;
    private List<InvoicePdfItemData> items;
    private String originalInvoiceNumber;
    private boolean cancellation;


    public boolean isCancellation() {
        return cancellation;
    }
    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getSellerInfo() {
        return sellerInfo;
    }

    public void setSellerInfo(String sellerInfo) {
        this.sellerInfo = sellerInfo;
    }

    public String getCustomerInfo() {
        return customerInfo;
    }

    public void setCustomerInfo(String customerInfo) {
        this.customerInfo = customerInfo;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getVatAmount() {
        return vatAmount;
    }

    public void setVatAmount(double vatAmount) {
        this.vatAmount = vatAmount;
    }

    public List<InvoicePdfItemData> getItems() {
        return items;
    }

    public void setItems(List<InvoicePdfItemData> items) {
        this.items = items;
    }

    public String getOriginalInvoiceNumber() {
        return originalInvoiceNumber;
    }

    public void setOriginalInvoiceNumber(String originalInvoiceNumber) {
        this.originalInvoiceNumber = originalInvoiceNumber;
    }
    public void setCancellation(boolean cancellation) {
        this.cancellation = cancellation;
    }
}
