package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;

@Component
public class CartMapper {

    public CartItemInfoDto cartToCartInfoDto(CartItem cartItem) {
        Performance perf = cartItem.getPerformance();
        Event event = perf.getEvent();

        Long id = perf.getPerformanceId();
        String title = event != null ? event.getTitle() : null;
        String place = String.join(" • ",
            perf.getCity(),
            perf.getVenue()
        );
        String date =
            perf.getDate() != null && perf.getTime() != null
                ? perf.getDate() + "T" + perf.getTime()
                : (perf.getDate() != null ? perf.getDate().toString() : null);
        double price = perf.getStandingPrice() != null ? perf.getStandingPrice() : 0.0;
        int quantity = cartItem.getQuantity();
        boolean unavailable = cartItem.isUnavailable();

        return new CartItemInfoDto(id, title, place, date, price, quantity, unavailable);
    }
}