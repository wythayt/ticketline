package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CartItemDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Merch;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.domain.repository.VenueSectorRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public CartItemDto cartToCartInfoDto(CartItem cartItem) {
        Merch merch = cartItem.getMerch();
        if (merch != null) {
            String imageId = merch.getImageId();
            String category = merch.getPriceType() != null ? merch.getPriceType().name() : null;
            double price = merch.getPrice() * cartItem.getQuantity();

            return new CartItemDto(
                cartItem.getCartItemId(),
                merch.getMerchId(),
                merch.getTitle(),
                null,
                null,
                price,
                cartItem.getQuantity(),
                cartItem.isUnavailable(),
                null,
                null,
                category,
                imageId,
                merch.getDescription()
            );
        }

        Map<String, Integer> categories = cartItem.getCategories();
        Map<String, Integer> categoriesDto = categories != null ? new HashMap<>(categories) : null;
        List<String> seats = null;

        Performance perf = cartItem.getPerformance();
        if (perf == null) {
            return new CartItemDto(
                cartItem.getCartItemId(),
                null,
                null,
                null,
                null,
                0.0,
                cartItem.getQuantity(),
                cartItem.isUnavailable(),
                null,
                categoriesDto,
                null,
                null,
                null
            );
        }
        Event event = perf.getEvent();

        Long performanceId = perf.getPerformanceId();
        Long cartItemId = cartItem.getCartItemId();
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
            PerformanceSector perfSector = performanceSectorRepository.findSector(performanceId, cartItem.getSectorId());
            if (perfSector != null) {
                price = perfSector.getPrice() * quantity;
            }
            // categories for SECTOR are stored on the cart item
        } else if (cartItem.getSeatIds() != null && !cartItem.getSeatIds().isEmpty()) {
            seats = cartItem.getSeatIds().stream()
                .map(seatId -> {
                    PerformanceSeat ps = performanceSeatRepository.findSeat(performanceId, seatId);
                    if (ps == null) {
                        return "Seat ID " + seatId;
                    }
                    VenueSeat vs = ps.getSeat();
                    return "Row " + vs.getRow() + " Seat " + vs.getSeatNumber();
                })
                .toList();

            price = cartItem.getSeatIds().stream()
                .map(seatId -> performanceSeatRepository.findSeat(performanceId, seatId))
                .filter(seat -> seat != null)
                .mapToDouble(PerformanceSeat::getPrice)
                .sum();
        } else if (perf.getStandingPrice() != null) {
            price = perf.getStandingPrice() * quantity;

            if (categoriesDto == null) categoriesDto = new HashMap<>();
            categoriesDto.put("Standing", quantity);
        }

        return new CartItemDto(
            cartItemId,
            null,
            title,
            place,
            date,
            price,
            quantity,
            unavailable,
            seats,
            categoriesDto,
            null,
            null,
            null
        );
    }
}
