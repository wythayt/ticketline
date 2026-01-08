package ticketline.api.dto.user_account;

import jakarta.validation.constraints.NotBlank;

public class CreateManualPaymentMethodRequestDto {

    @NotBlank
    private String cardNumber;

    @NotBlank
    private String expiry;

    @NotBlank
    private String cvc;

    public CreateManualPaymentMethodRequestDto() {
    }

    public CreateManualPaymentMethodRequestDto(String cardNumber,
                                            String expiry,
                                            String cvc) {
        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvc = cvc;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public String getCvc() {
        return cvc;
    }

    public void setCvc(String cvc) {
        this.cvc = cvc;
    }

}
