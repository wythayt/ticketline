package ticketline.application.user_account;

import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.domain.model.PaymentMethod;

import java.util.List;

public interface PaymentMethodService {
    List<PaymentMethodDto> list(Long userId);

    PaymentMethodDto add(CreatePaymentMethodRequestDto req);

    void delete(String paymentRef);
}
