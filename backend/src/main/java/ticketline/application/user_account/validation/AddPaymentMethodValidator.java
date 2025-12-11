package ticketline.application.user_account.validation;

import org.springframework.stereotype.Component;
import ticketline.api.dto.user_account.BillingAddressDto;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;

@Component
public class AddPaymentMethodValidator {

    public void validate(CreatePaymentMethodRequestDto req) {
    }

    private void validateAddress(BillingAddressDto a) {
    }

    private boolean isBlank(String s) {
        return false;
    }
}
