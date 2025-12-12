package ticketline.application.user_account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.application.security.CurrentUserProvider;
import ticketline.application.user_account.validation.AddPaymentMethodValidator;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.repository.PaymentMethodRepository;
import ticketline.infrastructure.psp.PSPClient;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PSPClient pspClient;
    private final AddPaymentMethodValidator paymentMethodValidator;
    private final CurrentUserProvider currentUser;

    public PaymentMethodServiceImpl(PaymentMethodRepository paymentMethodRepository,
                                    PSPClient pspClient,
                                    AddPaymentMethodValidator paymentMethodValidator,
                                    CurrentUserProvider currentUser) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.pspClient = pspClient;
        this.paymentMethodValidator = paymentMethodValidator;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentMethodDto> list(Long userId) {
        return Collections.emptyList();
    }

    @Override
    public PaymentMethod add(CreatePaymentMethodRequestDto req) {
        paymentMethodValidator.validate(req);
        return null;
    }

    @Override
    public void delete(String paymentRef) {
    }
}
