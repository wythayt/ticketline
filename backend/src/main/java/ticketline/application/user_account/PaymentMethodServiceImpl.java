package ticketline.application.user_account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.CreateManualPaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.api.mapper.BillingAddressMapper;
import ticketline.api.mapper.PaymentMethodMapper;
import ticketline.application.user_account.validation.AddPaymentMethodValidator;
import ticketline.domain.model.BillingAddress;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.model.User;
import ticketline.domain.repository.PaymentMethodRepository;
import ticketline.infrastructure.exception.NotFoundException;
import ticketline.infrastructure.exception.unchecked.DuplicatePaymentMethodException;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import ticketline.infrastructure.stripe.StripeService;

import java.util.List;
import java.util.UUID;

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
    public PaymentMethodDto addManual(CreateManualPaymentMethodRequestDto req) {
        if (req == null) {
            throw new ValidationException("request", "Request body must not be null");
        }

        String rawNumber = sanitizeDigits(req.getCardNumber());
        if (rawNumber.length() < 12 || rawNumber.length() > 19) {
            throw new ValidationException("cardNumber", "Card number length must be 12-19 digits");
        }
        if (!passesLuhn(rawNumber)) {
            throw new ValidationException("cardNumber", "Invalid card number");
        }

        String expiry = req.getExpiry();
        int[] exp = parseExpiry(expiry);
        int expMonth = exp[0];
        int expYear = exp[1];

        String cvc = req.getCvc();
        if (cvc == null || !cvc.matches("^\\d{3}$")) {
            throw new ValidationException("cvc", "CVC must be 3 digits");
        }

        User user = userAccountService.getCurrentUser();
        String brand = detectBrand(rawNumber);
        String last4 = rawNumber.substring(rawNumber.length() - 4);

        var existing = paymentMethodRepository.findAllByUserId(user.getId()).stream()
            .filter(pm -> brand.equals(pm.getBrand()))
            .filter(pm -> last4.equals(pm.getLast4()))
            .filter(pm -> pm.getExpMonth() == expMonth && pm.getExpYear() == expYear)
            .findFirst();

        if (existing.isPresent()) {
            return mapper.toDto(existing.get());
        }

        PaymentMethod entity = new PaymentMethod();
        entity.setUser(user);
        entity.setPaymentRef("local_" + UUID.randomUUID());

        entity.setBrand(brand);
        entity.setLast4(last4);
        entity.setExpMonth(expMonth);
        entity.setExpYear(expYear);

        entity.setBillingAddress(defaultBillingAddress());

        PaymentMethod saved = paymentMethodRepository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    public void delete(String paymentRef) {
        User user = userAccountService.getCurrentUser();

        PaymentMethod pm = paymentMethodRepository.findByUserIdAndPaymentRef(user.getId(), paymentRef)
            .orElseThrow(() -> new NotFoundException("Payment method not found"));

        if (pm.getPaymentRef() != null && !pm.getPaymentRef().startsWith("local_")) {
            stripeService.detachPaymentMethod(pm.getPaymentRef());
        }

        paymentMethodRepository.delete(pm);
    }

    private String sanitizeDigits(String value) {
        if (value == null) return "";
        return value.replaceAll("\\D+", "");
    }

    private boolean passesLuhn(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private int[] parseExpiry(String expiry) {
        if (expiry == null) {
            throw new ValidationException("expiry", "Expiry must not be empty");
        }
        String[] parts = expiry.split("/");
        if (parts.length != 2) {
            throw new ValidationException("expiry", "Expiry must be in MM/YY format");
        }
        int month;
        int year;
        try {
            month = Integer.parseInt(parts[0].trim());
            year = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("expiry", "Expiry must be numeric");
        }
        if (month < 1 || month > 12) {
            throw new ValidationException("expiry", "Expiry month must be 01-12");
        }
        if (year < 0 || year > 99) {
            throw new ValidationException("expiry", "Expiry year must be 00-99");
        }
        return new int[]{month, 2000 + year};
    }

    private String detectBrand(String digits) {
        if (digits.startsWith("4")) {
            return "VISA";
        }
        int prefix2 = Integer.parseInt(digits.substring(0, Math.min(2, digits.length())));
        int prefix4 = Integer.parseInt(digits.substring(0, Math.min(4, digits.length())));
        if ((prefix2 >= 51 && prefix2 <= 55) || (prefix4 >= 2221 && prefix4 <= 2720)) {
            return "MASTERCARD";
        }
        return "CARD";
    }

    private BillingAddress defaultBillingAddress() {
        BillingAddress address = new BillingAddress();
        address.setLine1("N/A");
        address.setLine2(null);
        address.setCity("N/A");
        address.setPostalCode("00000");
        address.setCountry("US");
        return address;
    }
}
