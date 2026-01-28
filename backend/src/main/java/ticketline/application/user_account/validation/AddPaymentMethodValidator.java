package ticketline.application.user_account.validation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ticketline.api.dto.user_account.BillingAddressDto;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.infrastructure.exception.unchecked.ValidationException;

@Component
public class AddPaymentMethodValidator {

    public void validate(CreatePaymentMethodRequestDto req) {
        if (req == null) {
            throw new ValidationException(
                "request",
                "Request body must not be null"
            );
        }

        String paymentRef = req.getPaymentRef();
        if (isBlank(paymentRef)) {
            throw new ValidationException(
                "paymentRef",
                "Payment reference must not be empty"
            );
        }

        if (!paymentRef.startsWith("pm_")) {
            throw new ValidationException(
                "paymentRef",
                "Payment reference must start with 'pm_'"
            );
        }

        if (paymentRef.length() > 255) {
            throw new ValidationException(
                "paymentRef",
                "Payment reference length must be <= 255"
            );
        }

        BillingAddressDto address = req.getBillingAddress();

        validateAddress(address);

    }

    private void validateAddress(BillingAddressDto a) {
        if (a == null) {
            throw new ValidationException(
                "billingAddress",
                "Billing address must not be null"
            );
        }
        if (isBlank(a.getLine1())) {
            throw new ValidationException(
                "line1",
                "Address line1 must not be empty"
            );
        }
        if (a.getLine1().length() > 255) {
            throw new ValidationException(
                "line1",
                "Address line1 length must be <= 255"
            );
        }

        if (a.getLine2() != null && a.getLine2().length() > 255) {
            throw new ValidationException(
                "line2",
                "Address line2 length must be <= 255"
            );
        }

        if (isBlank(a.getCity())) {
            throw new ValidationException(
                "city",
                "City must not be empty"
            );
        }
        if (a.getCity().length() > 120) {
            throw new ValidationException(
                "city",
                "City length must be <= 120"
            );
        }

        if (isBlank(a.getPostalCode())) {
            throw new ValidationException(
                "postalCode",
                "Postal code must not be empty"
            );
        }
        if (a.getPostalCode().length() > 32) {
            throw new ValidationException(
                "postalCode",
                "Postal code length must be <= 32"
            );
        }

        if (isBlank(a.getCountry())) {
            throw new ValidationException(
                "country",
                "Country must not be empty"
            );
        }
        if (a.getCountry().length() != 2) {
            throw new ValidationException(
                "country",
                "Country must be ISO-2 code"
            );
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
