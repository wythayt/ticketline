package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Cart;
import ticketline.domain.model.User;


public interface CartRepository extends JpaRepository<Cart, Long> {
    Cart findCartByUser(User user);
    void deleteByUser(User user);
}
