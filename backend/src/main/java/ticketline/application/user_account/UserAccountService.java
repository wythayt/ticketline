package ticketline.application.user_account;

import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.domain.model.User;

public interface UserAccountService {
    User getCurrentUser();

    User updateProfile(ProfileUpdateRequestDto req);

    void changePassword(PasswordChangeRequestDto req);

    void deleteAccount();

    String createStripeCustomer(User user);
}
