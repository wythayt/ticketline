package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    CartItem findByCart_CartIdAndPerformance_PerformanceId(Long cartId, Long performanceId) throws NullPointerException;

    CartItem findByCartAndPerformance(Cart cart, Performance performance);
}
