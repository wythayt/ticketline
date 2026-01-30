package ticketline.application;

import ticketline.api.dto.MerchDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing merchandise and user points.
 */
public interface MerchService {

    /**
     * Retrieves all merchandise items.
     *
     * @return list of MerchDto representing all merchandise
     */
    List<MerchDto> getAllMerch();

    /**
     * Adds points to a user's account.
     *
     * @param user  the user to whom points will be added
     * @param total the total points to add
     */
    void addPointsToUser(User user, double total);

    /**
     * Deducts points from a user's account.
     *
     * @param user   the user from whom points will be deducted
     * @param points the number of points to deduct
     */
    void takePointsFromUser(User user, int points);

    /**
     * Retrieves the current points of a user.
     *
     * @param user the user whose points are requested
     * @return the number of points the user has
     */
    int getUserPoints(User user);

    /**
     * Updates the quantity of a merchandise item.
     *
     * @param merch    the merchandise item to update
     * @param quantity the new quantity
     */
    void changedMerchQuantity(Merch merch, int quantity);

    /**
     * Retrieves a merchandise cart item for a user.
     *
     * @param userId  the ID of the user
     * @param merchId the ID of the merchandise item
     * @return an Optional containing the CartItem if found, otherwise empty
     */
    Optional<CartItem> getMerchCartItem(Long userId, long merchId);
}
