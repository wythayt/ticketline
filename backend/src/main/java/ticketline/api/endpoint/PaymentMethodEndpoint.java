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

    @GetMapping("")
    public List<PaymentMethodDto> list() {
        User user = userAccountService.getCurrentUser();
        return paymentMethodService.list(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodDto add(@RequestBody @Valid CreatePaymentMethodRequestDto dto) {
        return paymentMethodService.add(dto);
    }

    @PostMapping("/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodDto addManual(@RequestBody @Valid CreateManualPaymentMethodRequestDto dto) {
        return paymentMethodService.addManual(dto);
    }

    @DeleteMapping("/{paymentRef}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("paymentRef") String paymentRef) {
        paymentMethodService.delete(paymentRef);
    }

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
