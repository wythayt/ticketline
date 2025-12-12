package ticketline.api.endpoint;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.api.mapper.PaymentMethodMapper;
import ticketline.application.user_account.PaymentMethodService;
import ticketline.application.user_account.UserAccountService;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.model.User;

import java.util.List;

@RestController
@RequestMapping("/api/account/payments")
public class PaymentMethodEndpoint {

    private final PaymentMethodService paymentMethodService;
    private final UserAccountService userAccountService;
    private final PaymentMethodMapper paymentMethodMapper;

    public PaymentMethodEndpoint(PaymentMethodService paymentMethodService, UserAccountService userAccountService,
                                 PaymentMethodMapper paymentMethodMapper) {
        this.paymentMethodService = paymentMethodService;
        this.userAccountService = userAccountService;
        this.paymentMethodMapper = paymentMethodMapper;
    }

    @GetMapping("")
    public List<PaymentMethodDto> list() {
        User user = userAccountService.getCurrentUser();
        return paymentMethodService.list(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodDto add(@RequestBody @Valid CreatePaymentMethodRequestDto dto) {
        PaymentMethod saved = paymentMethodService.add(dto);
        return paymentMethodMapper.toDto(saved);
    }

    @DeleteMapping("/{paymentRef}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String paymentRef) {
        paymentMethodService.delete(paymentRef);
    }
}
