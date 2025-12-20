package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;

import java.util.List;

@Component
public class CartMapper {
    private final VenueSeatRepository venueSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;

    public CartMapper(VenueSeatRepository venueSeatRepository,
                      VenueSectorRepository venueSectorRepository,
                      SeatmapSeatJpaRepository performanceSeatRepository,
                      SeatmapSectorJpaRepository performanceSectorRepository) {
        this.venueSeatRepository = venueSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.performanceSeatRepository = performanceSeatRepository;
        this.performanceSectorRepository = performanceSectorRepository;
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
        double price = 0.0;
        int quantity = cartItem.getQuantity();
        boolean unavailable = cartItem.isUnavailable();

        if (cartItem.getSectorId() != null) {
            PerformanceSector perfSector = performanceSectorRepository.findSector(id, cartItem.getSectorId());
            if (perfSector != null) {
                price = perfSector.getPrice();
            }
            VenueSector venueSector = venueSectorRepository.findVenueSectorBySectorId(cartItem.getSectorId());
            if (venueSector != null) {
                category = venueSector.getCategory();
            }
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

            price = cartItem.getSeatIds().stream()
                .map(seatId -> performanceSeatRepository.findSeat(id, seatId))
                .filter(seat -> seat != null)
                .mapToDouble(PerformanceSeat::getPrice)
                .sum();
        } else if (perf.getStandingPrice() != null) {
            price = perf.getStandingPrice();
        }

        return new CartItemInfoDto(id, title, place, date, price, quantity, unavailable, seats, category);
    }
}
