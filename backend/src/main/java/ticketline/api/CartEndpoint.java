package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.application.CartService;
import java.util.stream.Stream;

//todo delete @RequestParam from addTicketToCart, after test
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
     */
    @GetMapping
    public Stream<CartItemInfoDto> getCartByUserId(@RequestParam("userId") long userId) {
        return cartService.getCartByUserId(userId);
    }

    /**
     * Add a specified quantity of tickets for a performance to the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to add
     * @param quantity      number of tickets to add
     */
    @PostMapping("/add")
    public void addTicketToCart(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) {
        cartService.addTicketToCart(userId, performanceId, quantity);
    };

    /**
     * Change the quantity of a specific ticket in the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to update
     * @param quantity      new quantity to set for the ticket
     */
    @PostMapping("/change")
    public void changeTicketQuantity(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId, @RequestParam("quantity") int quantity) {
        cartService.changeTicketQuantity(userId, performanceId, quantity);
    };

    /**
     * Remove a specific ticket from the user's cart.
     *
     * @param userId        id of the user whose cart will be modified
     * @param performanceId id of the performance to remove
     */
    @PostMapping("/delete")
    public void deleteTicket(@RequestParam("userId") long userId, @RequestParam("performanceId") long performanceId) {
        cartService.deleteTicket(userId, performanceId);
    };

    /**
     * Remove all tickets from the user's cart.
     *
     * @param userId id of the user whose cart will be cleared
     */
    @PostMapping("/deleteAll")
    public void deleteAllTickets(@RequestParam("userId") long userId) {
        cartService.deleteAllTickets(userId);
    }

    /**
     * Checkout all items in the user's cart.
     *
     * @param userId id of the user who checks out
     */
    @PostMapping("/checkout")
    public void checkout(@RequestParam("userId") long userId) {
        cartService.checkout(userId);
    }

    /**
     * Get total price of all tickets in the user's cart.
     *
     * @param userId id of the user
     * @return total price
     */
    @GetMapping("/total")
    public double getTotal(@RequestParam("userId") long userId) {
        return cartService.getTotal(userId);
    }
}
