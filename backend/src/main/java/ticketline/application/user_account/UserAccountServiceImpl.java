package ticketline.application.user_account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.application.security.CurrentUserProvider;
import ticketline.application.user_account.validation.ChangePasswordValidator;
import ticketline.application.user_account.validation.UpdateProfileValidator;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;

@Service
@Transactional
public class UserAccountServiceImpl implements UserAccountService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UpdateProfileValidator updateProfileValidator;
    private final ChangePasswordValidator changePasswordValidator;
    private final CurrentUserProvider currentUser;

    public UserAccountServiceImpl(UserRepository userRepository,
                                  PasswordHasher passwordHasher,
                                  UpdateProfileValidator updateProfileValidator,
                                  ChangePasswordValidator changePasswordValidator,
                                  CurrentUserProvider currentUser) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.updateProfileValidator = updateProfileValidator;
        this.changePasswordValidator = changePasswordValidator;
        this.currentUser = currentUser;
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
        updateProfileValidator.validate(req);

        User user = getCurrentUser();

        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());

        return userRepository.save(user);
    }

    @Override
    public void changePassword(PasswordChangeRequestDto req) {
        changePasswordValidator.validate(req);
        User user = getCurrentUser();
        user.setPasswordHash(passwordHasher.hash(req.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void deleteAccount() {
        User user = getCurrentUser();
        userRepository.delete(user);
    }
}
