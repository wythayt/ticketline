package ticketline.application.user_account;

import ticketline.api.dto.user_account.PasswordChangeRequestDto;
import ticketline.api.dto.user_account.ProfileUpdateRequestDto;
import ticketline.domain.model.User;

/**
 * Service interface for managing user accounts.
 */
public interface UserAccountService {

    /**
     * Retrieves the currently authenticated user.
     *
     * @return the current User
     */
    User getCurrentUser();

    /**
     * Updates the profile of the current user.
     *
     * @param req the profile update request DTO
     * @return the updated User
     */
    User updateProfile(ProfileUpdateRequestDto req);

    /**
     * Changes the password of the current user.
     *
     * @param req the password change request DTO
     */
    void changePassword(PasswordChangeRequestDto req);

    /**
     * Deletes the account of the current user.
     */
    void deleteAccount();

    /**
     * Creates a Stripe customer for the given user.
     *
     * @param user the user for whom to create the Stripe customer
     * @return the Stripe customer ID
     */
    String createStripeCustomer(User user);
}
