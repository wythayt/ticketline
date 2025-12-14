package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;

import java.util.List;

@Component
public class CartMapper {
    private VenueSeatRepository venueSeatRepository;
    private VenueSectorRepository venueSectorRepository;

    public CartMapper(VenueSeatRepository venueSeatRepository,
                      VenueSectorRepository venueSectorRepository) {
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
    }

    public CartItemInfoDto cartToCartInfoDto(CartItem cartItem) {
        String category = null;
        List<String> seats = null;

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

        if (cartItem.getSectorId() != null) {

            category = venueSectorRepository.findVenueSectorBySectorId(cartItem.getSectorId()).getCategory();
        } else if (cartItem.getSeatIds() != null && !cartItem.getSeatIds().isEmpty()) {

            seats = cartItem.getSeatIds().stream()
                .map(seatId -> {
                    VenueSeat vs = venueSeatRepository.findById(seatId).orElse(null);
                    if (vs != null) {
                        return "Row " + vs.getRow() + " Seat " + vs.getSeatNumber();
                    } else {
                        return "Seat ID " + seatId;
                    }
                })
                .toList();

        }

        return new CartItemInfoDto(id, title, place, date, price, quantity, unavailable, seats, category);
    }
}