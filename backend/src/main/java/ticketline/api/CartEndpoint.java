package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.application.CartService;
import ticketline.infrastructure.exception.NotFoundException;

import java.util.stream.Stream;

@RestController
@RequestMapping("/api/cart")
public class CartEndpoint {
    private final CartService cartService;

    public CartEndpoint(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Retrieve cart items for a given user.
     *
     * @param userId the id of the user whose cart should be returned
     * @return a stream of CartItemDto representing items in the user's cart
     * @throws NotFoundException if userId is invalid
     *
     */
    @GetMapping
    public Stream<CartItemInfoDto> getCartByUserId(@RequestParam("userId") long userId) throws NotFoundException {
        return cartService.getCartByUserId(userId);
    }

    /**
     * Add a specified quantity of tickets for a performance to the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to add
     * @param quantity      number of tickets to add
     * @throws NotFoundException if userId or performanceId is invalid
     *
     */
    @PostMapping("/add")
    public void addTicketToCart(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) throws NotFoundException, IllegalArgumentException {
        cartService.addTicketToCart(userId, performanceId, quantity);
    };

    /**
     * Change the quantity of a specific ticket in the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to update
     * @param quantity      new quantity to set for the ticket
     * @throws NotFoundException if userId or performanceId is invalid
     *
     */
    @PostMapping("/change")
    public void changeTicketQuantity(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) throws NotFoundException {
        cartService.changeTicketQuantity(userId, performanceId, quantity);
    };

    /**
     * Remove a specific ticket from the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to remove
     * @throws NotFoundException if userId or performanceId is invalid
     *
     */
    @PostMapping("/delete")
    public void deleteTicket(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId) throws NotFoundException {
        cartService.deleteTicket(userId, performanceId);
    };

    /**
     * Remove all tickets from the user's cart.
     *
     * @param userId id of the user whose cart will be cleared
     * @throws NotFoundException if userId is invalid
     *
     */
    @PostMapping("/deleteAll")
    public void deleteAllTickets(@RequestParam("performanceId") long userId) throws NotFoundException {
        cartService.deleteAllTickets(userId);
    };
}
