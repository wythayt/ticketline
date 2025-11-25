package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
