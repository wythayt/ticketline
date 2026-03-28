package ticketline.application.user_account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.application.security.CurrentUserProvider;
import ticketline.application.user_account.validation.ChangePasswordValidator;
import ticketline.application.user_account.validation.UpdateProfileValidator;
import ticketline.domain.model.User;
import ticketline.domain.repository.*;
import ticketline.infrastructure.security.registration.PasswordHasher;
import ticketline.infrastructure.stripe.StripeService;

@Service
@Transactional
public class UserAccountServiceImpl implements UserAccountService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UpdateProfileValidator updateProfileValidator;
    private final ChangePasswordValidator changePasswordValidator;
    private final CurrentUserProvider currentUser;
    private final StripeService stripeService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final CheckoutSessionRepository checkoutSessionRepository;
    private final UnlockRequestRepository unlockRequestRepository;

    public UserAccountServiceImpl(UserRepository userRepository,
                                  PasswordHasher passwordHasher,
                                  UpdateProfileValidator updateProfileValidator,
                                  ChangePasswordValidator changePasswordValidator,
                                  CurrentUserProvider currentUser,
                                  StripeService stripeService,
                                  PasswordResetTokenRepository passwordResetTokenRepository,
                                  PaymentMethodRepository paymentMethodRepository,
                                  CheckoutSessionRepository checkoutSessionRepository,
                                  UnlockRequestRepository unlockRequestRepository) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.updateProfileValidator = updateProfileValidator;
        this.changePasswordValidator = changePasswordValidator;
        this.currentUser = currentUser;
        this.stripeService = stripeService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.unlockRequestRepository = unlockRequestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        var auth = currentUser.get();
        return userRepository.findByEmailIgnoreCase(auth.getEmail())
            .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    @Override
    public User updateProfile(ProfileUpdateRequestDto req) {
        User user = getCurrentUser();
        var existing = userRepository.findByEmailIgnoreCase(req.getEmail());
        updateProfileValidator.validate(req, user, existing);

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());

        return userRepository.save(user);
    }

    @Override
    public void changePassword(PasswordChangeRequestDto req) {
        User user = getCurrentUser();
        changePasswordValidator.validate(req, user.getPasswordHash());
        user.setPasswordHash(passwordHasher.hash(req.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void deleteAccount() {
        var auth = currentUser.get();
        var email = auth.getEmail();
        // TODO: cleanup sub-resources
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            passwordResetTokenRepository.deleteByUser(user);
            paymentMethodRepository.deleteByUser(user);
            checkoutSessionRepository.deleteByUser(user);
            unlockRequestRepository.deleteByUserId(user.getId());

            userRepository.delete(user);
        });
    }

    @Transactional
    public String createStripeCustomer(User user) {

        if (user.getStripeCustomerId() != null) {
            return user.getStripeCustomerId();
        }

        var customer = stripeService.createCustomer(
            user.getEmail(),
            user.getFirstName(),
            user.getLastName()
        );

        user.setStripeCustomerId(customer.getId());
        userRepository.save(user);

        return customer.getId();
    }
}
