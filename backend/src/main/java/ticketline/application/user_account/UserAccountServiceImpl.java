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
    public User getProfile() {
        return null;
    }

    @Override
    public User updateProfile(ProfileUpdateRequestDto req) {
        updateProfileValidator.validate(req);
        return null;
    }

    @Override
    public void changePassword(PasswordChangeRequestDto req) {
        changePasswordValidator.validate(req);
    }

    @Override
    public void deleteAccount() {
    }
}
