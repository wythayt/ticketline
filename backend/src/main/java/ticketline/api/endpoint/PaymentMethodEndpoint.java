package ticketline.api.endpoint;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.api.mapper.PaymentMethodMapper;
import ticketline.application.user_account.PaymentMethodService;
import ticketline.domain.model.PaymentMethod;

import java.util.List;

@RestController
@RequestMapping("/api/account/payment-methods")
public class PaymentMethodEndpoint {

    private final PaymentMethodService paymentMethodService;
    private final PaymentMethodMapper paymentMethodMapper;

    public PaymentMethodEndpoint(PaymentMethodService paymentMethodService,
                                 PaymentMethodMapper paymentMethodMapper) {
        this.paymentMethodService = paymentMethodService;
        this.paymentMethodMapper = paymentMethodMapper;
    }

    @GetMapping
    public List<PaymentMethodDto> list() {
        List<PaymentMethod> methods = paymentMethodService.list();
        return methods.stream().map(paymentMethodMapper::toDto).toList();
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
