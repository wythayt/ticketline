package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.JournalTicketDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;

import java.util.List;

@Component
public class JournalMapper {
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;

    public JournalMapper(
        SeatmapSeatJpaRepository performanceSeatRepository,
        SeatmapSectorJpaRepository performanceSectorRepository
    ) {
        this.performanceSeatRepository = performanceSeatRepository;
        this.performanceSectorRepository = performanceSectorRepository;
    }

    /**
     * Converts a cart item into a journal ticket entry.
     *
     * @param cartItem  cart item to convert
     * @param receiptId receipt id for the purchase
     * @return mapped TicketInfo or null if input is null
     */
    public TicketInfo cartItemToTicketInfo(CartItem cartItem, long receiptId) {
        if (cartItem == null) {
            return null;
        }

        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setPerformance(cartItem.getPerformance());
        ticketInfo.setQuantity(cartItem.getQuantity());
        List<Long> seatIds = cartItem.getSeatIds();
        ticketInfo.setSeatIds(seatIds != null ? List.copyOf(seatIds) : null);
        Long sectorId = cartItem.getSectorId();
        if (sectorId != null) {
            ticketInfo.setSectorId(sectorId);
        }
        ticketInfo.setReceiptId(receiptId);
        return ticketInfo;
    }

    /**
     * Converts a journal ticket entry back into a cart item.
     *
     * @param ticketInfo ticket info to convert
     * @return mapped CartItem or null if input is null
     */
    public CartItem ticketInfoToCartItem(TicketInfo ticketInfo) {
        if (ticketInfo == null) {
            return null;
        }

        CartItem cartItem = new CartItem();
        cartItem.setPerformance(ticketInfo.getPerformance());
        cartItem.setQuantity(ticketInfo.getQuantity());
        List<Long> seatIds = ticketInfo.getSeatIds();
        cartItem.setSeatIds(seatIds != null ? List.copyOf(seatIds) : null);
        long sectorId = ticketInfo.getSectorId();
        if (sectorId > 0) {
            cartItem.setSectorId(sectorId);
        }
        return cartItem;
    }

    public JournalTicketDto ticketInfoToDto(TicketInfo ticketInfo) {
        if (ticketInfo == null) {
            return null;
        }

        Performance perf = ticketInfo.getPerformance();
        Event event = perf != null ? perf.getEvent() : null;

        Long id = ticketInfo.getId();
        String title = event != null ? event.getTitle() : null;
        String place = perf != null
            ? String.join(" • ", perf.getCity(), perf.getVenue())
            : null;
        String data =
            perf != null && perf.getDate() != null && perf.getTime() != null
                ? perf.getDate() + "T" + perf.getTime()
                : (perf != null && perf.getDate() != null ? perf.getDate().toString() : null);
        double price = 0.0;
        int quantity = ticketInfo.getQuantity();
        List<String> seats = null;
        String category = null;

        if (perf != null && ticketInfo.getSectorId() > 0) {
            PerformanceSector perfSector =
                performanceSectorRepository.findSector(perf.getPerformanceId(), ticketInfo.getSectorId());
            if (perfSector != null) {
                price = perfSector.getPrice() * quantity;
                VenueSector venueSector = perfSector.getSector();
                if (venueSector != null) {
                    category = venueSector.getName();
                }
            }
        } else if (perf != null && ticketInfo.getSeatIds() != null && !ticketInfo.getSeatIds().isEmpty()) {
            seats = ticketInfo.getSeatIds().stream()
                .map(seatId -> {
                    PerformanceSeat ps = performanceSeatRepository.findSeat(perf.getPerformanceId(), seatId);
                    if (ps == null) {
                        return "Seat ID " + seatId;
                    }
                    VenueSeat vs = ps.getSeat();
                    return "Row " + vs.getRow() + " Seat " + vs.getSeatNumber();
                })
                .toList();

            price = ticketInfo.getSeatIds().stream()
                .map(seatId -> performanceSeatRepository.findSeat(perf.getPerformanceId(), seatId))
                .filter(seat -> seat != null)
                .mapToDouble(PerformanceSeat::getPrice)
                .sum();
        } else if (perf != null && perf.getStandingPrice() != null) {
            price = perf.getStandingPrice() * quantity;
            category = "Standing";
        }

        String type = ticketInfo.getType() != null ? ticketInfo.getType().name() : null;

        return new JournalTicketDto(
            id,
            title,
            place,
            data,
            price,
            quantity,
            seats,
            category,
            type
        );
    }
}
