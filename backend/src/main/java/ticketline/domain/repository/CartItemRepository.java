package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    /* Get all cart items for a given cart */
    CartItem findByCartAndPerformance(Cart cart, Performance performance);

    /* Get all cart items for a given cart */
    CartItem findByCartAndMerchMerchId(Cart cart, Long merchMerchId);

    @Query("""
        select ci
        from CartItem ci
        where ci.cart.user.id = :userId
          and ci.merch.merchId = :merchId
    """)
    Optional<CartItem> findMerchItemByUserIdAndMerchId(@Param("userId") Long userId,
                                                       @Param("merchId") long merchId);
}
