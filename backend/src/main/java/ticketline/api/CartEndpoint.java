package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.CartItemDto;

import java.util.stream.Stream;

//todo write urls
@RestController
@RequestMapping("/api/cart")
public class CartEndpoint {
    /**
     * Retrieve cart items for a given user.
     *
     * @param userId the id of the user whose cart should be returned
     * @return a stream of CartItemDto representing items in the user's cart
     * @throws IllegalArgumentException if userId is invalid
     *
     */
    @GetMapping
    public Stream<CartItemDto> getCartByUserId(@RequestParam("userId") long userId) throws IllegalArgumentException {
        return null;
    }

    /**
     * Add a specified quantity of tickets for a performance to the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to add
     * @param quantity      number of tickets to add
     @throws IllegalArgumentException if userId or performanceId is invalid
     *
     */
    @PostMapping("/add")
    public void addTicketToCart(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) throws IllegalArgumentException {};

    /**
     * Change the quantity of a specific ticket in the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to update
     * @param quantity      new quantity to set for the ticket
     * @throws IllegalArgumentException if userId or performanceId is invalid
     *
     */
    @PostMapping("/change")
    public void changeTicketQuantity(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) throws IllegalArgumentException {};

    /**
     * Remove a specific ticket from the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to remove
     * @throws IllegalArgumentException if userId or performanceId is invalid
     *
     */
    @PostMapping("/delete")
    public void deleteTicket(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId) throws IllegalArgumentException {};

    /**
     * Remove all tickets from the user's cart.
     *
     * @param userId id of the user whose cart will be cleared
     @throws IllegalArgumentException if userId is invalid
     *
     */
    @PostMapping("/deleteAll")
    public void deleteAllTickets(@RequestParam("performanceId") long userId) throws IllegalArgumentException {};
}
