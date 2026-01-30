package ticketline.api.endpoint;


import com.stripe.model.SetupIntent;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.CreateManualPaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.api.dto.user_account.SetupIntentResponseDto;

import ticketline.application.user_account.PaymentMethodService;
import ticketline.application.user_account.UserAccountService;

import ticketline.domain.model.User;
import ticketline.infrastructure.stripe.StripeService;

import java.util.List;

/**
 * REST endpoint for managing user payment methods.
 */
@RestController
@RequestMapping("/api/account/payments")
public class PaymentMethodEndpoint {

    private final PaymentMethodService paymentMethodService;
    private final UserAccountService userAccountService;
    private final StripeService stripeService;

    public PaymentMethodEndpoint(PaymentMethodService paymentMethodService, UserAccountService userAccountService,
                                 StripeService stripeService) {
        this.paymentMethodService = paymentMethodService;
        this.userAccountService = userAccountService;
        this.stripeService = stripeService;
    }

    /**
     * Returns all payment methods for the current user.
     *
     * @return list of payment methods
     */
    @GetMapping("")
    public List<PaymentMethodDto> list() {
        User user = userAccountService.getCurrentUser();
        return paymentMethodService.list(user.getId());
    }

    /**
     * Adds a new payment method via Stripe.
     *
     * @param dto payment method creation request
     * @return created payment method DTO
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodDto add(@RequestBody @Valid CreatePaymentMethodRequestDto dto) {
        return paymentMethodService.add(dto);
    }

    /**
     * Adds a manually entered payment method.
     *
     * @param dto manual payment method request
     * @return created payment method DTO
     */
    @PostMapping("/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodDto addManual(@RequestBody @Valid CreateManualPaymentMethodRequestDto dto) {
        return paymentMethodService.addManual(dto);
    }

    /**
     * Deletes a payment method reference.
     *
     * @param paymentRef payment method reference
     */
    @DeleteMapping("/{paymentRef}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("paymentRef") String paymentRef) {
        paymentMethodService.delete(paymentRef);
    }

    /**
     * Creates a Stripe setup intent for the current user.
     *
     * @return setup intent client secret response
     */
    @PostMapping("/setup-intent")
    public SetupIntentResponseDto setupIntent() {
        User user = userAccountService.getCurrentUser();

        String customerId = user.getStripeCustomerId();
        if (customerId == null) {
            customerId = userAccountService.createStripeCustomer(user);
        }

        SetupIntent intent = stripeService.createSetupIntent(customerId);
        return new SetupIntentResponseDto(intent.getClientSecret());
    }
}
