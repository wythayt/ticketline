package ticketline.application.user_account;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.api.mapper.BillingAddressMapper;
import ticketline.api.mapper.PaymentMethodMapper;
import ticketline.application.security.CurrentUserProvider;
import ticketline.application.user_account.validation.AddPaymentMethodValidator;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.model.User;
import ticketline.domain.repository.PaymentMethodRepository;
import ticketline.infrastructure.exception.NotFoundException;
import ticketline.infrastructure.exception.unchecked.DuplicatePaymentMethodException;

import ticketline.infrastructure.stripe.StripeService;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final AddPaymentMethodValidator paymentMethodValidator;
    private final UserAccountService userAccountService;
    private final StripeService stripeService;
    private final PaymentMethodMapper mapper;
    private final BillingAddressMapper billingAddressMapper;

    public PaymentMethodServiceImpl(PaymentMethodRepository paymentMethodRepository,
                                    AddPaymentMethodValidator paymentMethodValidator,
                                    UserAccountService userAccountService,
                                    StripeService stripeService,
                                    PaymentMethodMapper mapper,
                                    BillingAddressMapper billingAddressMapper) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentMethodValidator = paymentMethodValidator;
        this.userAccountService = userAccountService;
        this.stripeService = stripeService;
        this.mapper = mapper;
        this.billingAddressMapper = billingAddressMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentMethodDto> list(Long userId) {

        return paymentMethodRepository.findAllByUserId(userId)
            .stream()
            .map(mapper::toDto)
            .toList();
    }

    @Override
    public PaymentMethodDto add(CreatePaymentMethodRequestDto req) {
        paymentMethodValidator.validate(req);

        User user = userAccountService.getCurrentUser();
        String customerId = user.getStripeCustomerId();
        if (customerId == null) {
            customerId = userAccountService.createStripeCustomer(user);
        }

        paymentMethodRepository.findByUserIdAndPaymentRef(user.getId(), req.getPaymentRef())
            .ifPresent(x -> { throw new DuplicatePaymentMethodException(req.getPaymentRef()); });

        com.stripe.model.PaymentMethod stripePm =
            stripeService.attachPaymentMethodToCustomer(req.getPaymentRef(), customerId);


        PaymentMethod entity = new PaymentMethod();
        entity.setUser(user);
        entity.setPaymentRef(stripePm.getId());

        entity.setBillingAddress(
            billingAddressMapper.toEntity(req.getBillingAddress())
        );

        entity.setBrand(stripePm.getCard().getBrand());
        entity.setLast4(stripePm.getCard().getLast4());
        entity.setExpMonth(Math.toIntExact(stripePm.getCard().getExpMonth()));
        entity.setExpYear(Math.toIntExact(stripePm.getCard().getExpYear()));


        PaymentMethod saved = paymentMethodRepository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    public void delete(String paymentRef) {
        User user = userAccountService.getCurrentUser();

        PaymentMethod pm = paymentMethodRepository.findByUserIdAndPaymentRef(user.getId(), paymentRef)
            .orElseThrow(() -> new NotFoundException("Payment method not found"));

        stripeService.detachPaymentMethod(pm.getPaymentRef());

        paymentMethodRepository.delete(pm);
    }
}
