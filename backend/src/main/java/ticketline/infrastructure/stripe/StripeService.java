package ticketline.infrastructure.stripe;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentMethod;
import com.stripe.model.SetupIntent;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.SetupIntentCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ticketline.infrastructure.exception.unchecked.StripeServiceException;

import java.util.*;

@Service
public class StripeService {
    private final Logger log = LoggerFactory.getLogger(getClass());

    public StripeService(@Value("${stripe.secret-key}") String apiKey) {
        Stripe.apiKey = apiKey;
        log.info("Stripe API key is {}", (apiKey == null || apiKey.isBlank()) ? "MISSING" : "SET");
    }

    public Customer createCustomer(String email, String firstName, String lastName) {
        try {
            CustomerCreateParams.Builder b = CustomerCreateParams.builder();
            if (email != null && !email.isBlank()) b.setEmail(email);

            String name = ((firstName == null) ? "" : firstName) + " " + ((lastName == null) ? "" : lastName);
            name = name.trim();
            if (!name.isBlank()) b.setName(name);

            return Customer.create(b.build());
        } catch (Exception e) {
            throw new StripeServiceException("Failed to create Stripe customer", e);
        }
    }

    public SetupIntent createSetupIntent(String customerId) {
        try {
            SetupIntentCreateParams params =
                SetupIntentCreateParams.builder()
                    .setCustomer(customerId)
                    .addPaymentMethodType("card")
                    .build();

            return SetupIntent.create(params);

        } catch (Exception e) {
            throw new StripeServiceException("Failed to create Stripe setup intent", e);
        }
    }

    public PaymentMethod attachPaymentMethodToCustomer(String paymentMethodId, String customerId) {
        try {
            PaymentMethod pm = PaymentMethod.retrieve(paymentMethodId);

            if (pm.getCustomer() != null && customerId.equals(pm.getCustomer())) {
                return pm;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("customer", customerId);

            return pm.attach(params);
        } catch (StripeException e) {
            throw new StripeServiceException("Failed to attach payment method to customer", e);
        }
    }

    public void detachPaymentMethod(String paymentMethodId) {
        try {
            PaymentMethod pm = PaymentMethod.retrieve(paymentMethodId);
            pm.detach();
        } catch (StripeException e) {
            throw new StripeServiceException("Failed to detach payment method", e);
        }
    }
}
