package ticketline.application;

import ticketline.api.dto.CartItemDto;
import ticketline.domain.model.CartItem;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing user shopping carts.
 */
public interface CartService {

    /**
     * Retrieve all cart items for a given user.
     *
     * @param userId id of the user whose cart should be retrieved
     * @return List of CartItemInfoDto representing the user's cart contents
     * @throws NotFoundException if the user with the specified id does not exist
     */
    List<CartItemDto> getCartByUserId(long userId);

    /**
     * Add standing tickets for a performance to the user's cart.
     *
     * @param userId id of the user to whose cart the tickets will be added
     * @param performanceId id of the performance for which tickets are requested
     * @param quantity number of tickets to add
     * @throws NotFoundException if the user or performance with the specified id does not exist
     */
    void addStandingToCart(long userId, long performanceId, int quantity);

    /**
     * Increase the ticket quantity for a given performance in the user's cart.
     *
     * @param userId id of the user whose cart will be updated
     * @param performanceId id of the performance whose ticket quantity will be changed
     * @param quantity how many tickets to add; must be positive
     * @throws NotFoundException if the user or performance with the specified id does not exist
     * @throws IllegalArgumentException if there are not enough tickets available for the requested change
     */
    void changeTicketQuantity(long userId, long performanceId, int quantity);

    /**
     * Remove a specific performance entry from the user's cart.
     *
     * @param userId id of the user whose cart will be modified
     * @param cartItemId id of the cartItem to remove from the cart
     * @throws NotFoundException if the user or performance with the specified id does not exist
     *
     */
    void deleteTicket(long userId, long cartItemId);

    /**
     * This operation clears the cart contents for the given user.
     *
     * @param userId id of the user whose cart will be cleared
     * @throws NotFoundException if the user with the specified id does not exist
     */
    void deleteAllTickets(long userId);

    /**
     * This operation calculates the total price of the tickets in the user's cart.
     *
     * @param userId id of the user whose cart total will be calculated
     * @throws NotFoundException if the user with the specified id does not exist
     */
    double getTotal(long userId);

    /**
     * Check whether the specified CartItem can be fulfilled with current availability.
     *
     * @param cartItem CartItem to verify
     * @return true if sufficient tickets are available for the cart item, false otherwise
     * @throws NotFoundException if the referenced cartItem does not exist
     */
    boolean checkThatCartItemIsAvailable(CartItem cartItem);

    /**
     * Retrieves the cart items for a specific user by their user ID.
     *
     * @param userId the ID of the user whose cart items are to be retrieved
     * @return a list of cart items associated with the specified user
     */
    public List<CartItem> getCartItemsByUserId(Long userId);

    /**
     * Adds selected seats for a performance to the user's cart.
     *
     * @param userId        id of the user to whose cart the seats will be added
     * @param performanceId id of the performance for which seats are requested
     * @param seatIds       list of seat IDs to add to the cart
     */
    void addSeatsToCart(Long userId, long performanceId, List<Long> seatIds);

    /**
     * Adds tickets from a specific sector for a performance to the user's cart.
     *
     * @param userId        id of the user to whose cart the tickets will be added
     * @param performanceId id of the performance for which tickets are requested
     * @param sectorId      id of the sector from which tickets are requested
     * @param quantity      number of tickets to add
     */
    void addSectorToCart(Long userId, long performanceId, long sectorId, int quantity);

    /**
     * Calculates total number of tickets in the user's cart.
     *
     * @param userId id of the user whose cart quantity will be calculated
     * @return total ticket quantity across all cart items
     */
    int getTotalQuantity(long userId);

    /**
     * Adds merchandise items to the user's cart.
     *
     * @param userId   id of the user to whose cart the merchandise will be added
     * @param merchId  id of the merchandise item to add
     * @param quantity number of merchandise items to add
     */
    void addMerchToCart(Long userId, long merchId, int quantity);

    /**
     * Calculates total reward points for the user.
     *
     * @param userId id of the user whose reward points will be calculated
     * @return total reward points available to the user
     */
    int getTotalRewardPoints(long userId);

    /**
     * Retrieves the current reward points discount applied to the user's cart.
     *
     * @param userId id of the user whose reward points discount will be retrieved
     * @return current reward points discount applied to the user's cart
     */
    int getRewardPointsDiscount(long userId);

    /**
     * Sets a reward points discount for the user's cart.
     *
     * @param userId id of the user whose reward points discount will be set
     * @param points number of reward points to apply as a discount
     */
    void setRewardPointsDiscount(long userId, int points);

    /**
     * Clears any reward points discount applied to the user's cart.
     *
     * @param userId id of the user whose reward points discount will be cleared
     */
    void clearRewardPointsDiscount(long userId);

    /**
     * Retrieves a specific merchandise cart item for the user.
     *
     * @param userId  id of the user whose cart item will be retrieved
     * @param merchId id of the merchandise item to retrieve from the cart
     * @return Optional containing the CartItem if found, or empty if not found
     */
    Optional<CartItem> getMerchCartItem(Long userId, long merchId);

    /**
     *  Changes the quantity of a specific merchandise item in the user's cart.
     *
     * @param userId   id of the user whose cart will be updated
     * @param merchId  id of the merchandise item whose quantity will be changed
     * @param quantity new quantity for the merchandise item
     */
    void changeMerchCartItemQuantity(long userId, long merchId, int quantity);

    /**
     * Removes all merchandise items from the user's cart.
     *
     * @param userId id of the user whose merchandise cart items will be removed
     */
    void deleteAllMerch(long userId);
}
