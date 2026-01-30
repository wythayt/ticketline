package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Cart;
import ticketline.domain.model.User;

/**
 * Repository for managing Cart entities.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {
    /**
     * Finds a cart by the associated user.
     *
     * @param user the user whose cart is to be found
     * @return the cart associated with the user
     */
    Cart findCartByUser(User user);

    /**
     * Deletes the cart associated with the given user.
     *
     * @param user the user whose cart is to be deleted
     */
    void deleteByUser(User user);
}
