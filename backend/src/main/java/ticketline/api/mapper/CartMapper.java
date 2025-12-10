package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.domain.model.CartItem;

@Component
public class CartMapper {
    private final EventMapper eventMapper;

    public CartMapper(EventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    public CartItemInfoDto cartToCartInfoDto(CartItem cartItem) {
        return new CartItemInfoDto(eventMapper.performanceToDto(cartItem.getPerformance()), cartItem.getQuantity(), cartItem.isUnavailable());
    }
}
