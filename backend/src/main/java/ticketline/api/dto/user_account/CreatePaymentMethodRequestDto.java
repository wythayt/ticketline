package ticketline.api.dto.user_account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreatePaymentMethodRequestDto {

    @NotBlank
    private String pspToken;

    @NotBlank
    @Size(max = 40)
    private String brand;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String last4;

    @Min(1)
    @Max(12)
    private int expiryMonth;

    @Min(2000)
    private int expiryYear;

    @Valid
    private BillingAddressDto billingAddress;

    public CreatePaymentMethodRequestDto() {
    }

    public CreatePaymentMethodRequestDto(String pspToken, String brand, String last4,
                                         int expiryMonth, int expiryYear,
                                         BillingAddressDto billingAddress) {
        this.pspToken = pspToken;
        this.brand = brand;
        this.last4 = last4;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.billingAddress = billingAddress;
    }

    public String getPspToken() {
        return pspToken;
    }

    public void setPspToken(String pspToken) {
        this.pspToken = pspToken;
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
