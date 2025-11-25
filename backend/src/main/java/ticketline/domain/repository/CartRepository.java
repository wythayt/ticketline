package ticketline.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RequestParam;
import ticketline.api.dto.CartItemDto;
import ticketline.domain.model.Cart;
import ticketline.domain.model.User;

import java.util.stream.Stream;


public interface CartRepository extends JpaRepository<Cart, Long> {

    Cart findCartByUser(User user);
}
