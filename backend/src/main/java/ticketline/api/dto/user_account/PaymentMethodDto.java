package ticketline.api.dto.user_account;

public class PaymentMethodDto {

    private String paymentRef;
    private String brand;
    private String last4;
    private int expiryMonth;
    private int expiryYear;
    private BillingAddressDto billingAddress;

    public PaymentMethodDto() {
    }

    public PaymentMethodDto(String paymentRef, String brand, String last4,
                            int expiryMonth, int expiryYear, BillingAddressDto billingAddress) {
        this.paymentRef = paymentRef;
        this.brand = brand;
        this.last4 = last4;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.billingAddress = billingAddress;
    }

    public String getPaymentRef() {
        return paymentRef;
    }

    public void setPaymentRef(String paymentRef) {
        this.paymentRef = paymentRef;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getLast4() {
        return last4;
    }

    public void setLast4(String last4) {
        this.last4 = last4;
    }

    public int getExpiryMonth() {
        return expiryMonth;
    }

    public void setExpiryMonth(int expiryMonth) {
        this.expiryMonth = expiryMonth;
    }

    public int getExpiryYear() {
        return expiryYear;
    }

    public void setExpiryYear(int expiryYear) {
        this.expiryYear = expiryYear;
    }

    public BillingAddressDto getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(BillingAddressDto billingAddress) {
        this.billingAddress = billingAddress;
    }
}
