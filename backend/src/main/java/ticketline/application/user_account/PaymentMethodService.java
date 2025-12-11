package ticketline.application.user_account;

import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.domain.model.PaymentMethod;

import java.util.List;

public interface PaymentMethodService {
    List<PaymentMethod> list();

    PaymentMethod add(CreatePaymentMethodRequestDto req);

    void delete(String paymentRef);
}
