package ticketline.api.dto.user_account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreatePaymentMethodRequestDto {

    @NotBlank
    private String paymentRef;

    @Valid
    private BillingAddressDto billingAddress;

    public CreatePaymentMethodRequestDto() {
    }

    public CreatePaymentMethodRequestDto(String paymentRef,
                                         BillingAddressDto billingAddress) {
        this.paymentRef = paymentRef;
        this.billingAddress = billingAddress;
    }

    public String getPaymentRef() {
        return paymentRef;
    }

    public void setPaymentRef(String paymentRef) {
        this.paymentRef = paymentRef;
    }

    public BillingAddressDto getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(BillingAddressDto billingAddress) {
        this.billingAddress = billingAddress;
    }
}
