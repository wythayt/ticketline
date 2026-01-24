package ticketline.application;

import ticketline.api.dto.CartItemDto;
import ticketline.domain.model.CartItem;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.util.List;
import java.util.Optional;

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

    void addMerchToCart(Long userId, long merchId, int quantity);

    int getTotalRewardPoints(long userId);

    int getRewardPointsDiscount(long userId);

    void setRewardPointsDiscount(long userId, int points);

    void clearRewardPointsDiscount(long userId);

    Optional<CartItem> getMerchCartItem(Long userId, long merchId);

    void changeMerchCartItemQuantity(long userId, long merchId, int quantity);

    void deleteAllMerch(long userId);
}
