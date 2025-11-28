package ticketline.application;

import org.springframework.web.bind.annotation.RequestParam;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.infrastructure.exception.NotFoundException;

import java.util.stream.Stream;

public interface CartService {

    /**
     * Retrieve all cart items for a given user.
     *
     * @param userId id of the user whose cart should be retrieved
     * @return Stream of CartItemInfoDto representing the user's cart contents
     * @throws IllegalArgumentException if the provided userId is invalid
     */
    Stream<CartItemInfoDto> getCartByUserId(@RequestParam long userId) throws NotFoundException;

    /**
     * Add tickets for a performance to the user's cart.
     *
     * @param userId id of the user to whose cart the tickets will be added
     * @param performanceId id of the performance for which tickets are requested
     * @param quantity number of tickets to add
     * @throws IllegalArgumentException if userId or performanceId is invalid
     */
    void addTicketToCart(@RequestParam long userId, @RequestParam long performanceId, @RequestParam int quantity) throws NotFoundException;

    /**
     * Change the ticket quantity for a given performance in the user's cart.
     *
     * @param userId id of the user whose cart will be updated
     * @param performanceId id of the performance whose ticket quantity will be changed
     * @param quantity by this much the quantity of tickets will change
     * @throws IllegalArgumentException if userId or performanceId is invalid
     */
    void changeTicketQuantity(@RequestParam long userId, @RequestParam long performanceId, @RequestParam int quantity) throws NotFoundException;

    /**
     * Remove a specific performance entry from the user's cart.
     *
     * @param userId id of the user whose cart will be modified
     * @param performanceId id of the performance to remove from the cart
     * @throws IllegalArgumentException if userId or performanceId is invalid
     */
    void deleteTicket(@RequestParam long userId, @RequestParam long performanceId) throws NotFoundException;

    /**
     * This operation clears the cart contents for the given user.
     *
     * @param userId id of the user whose cart will be cleared
     * @throws IllegalArgumentException if the provided userId is invalid
     */
    void deleteAllTickets(@RequestParam long userId) throws NotFoundException;
}
