package ticketline.application.ticket;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapRepository;
import ticketline.domain.repository.TicketRepository;
import ticketline.infrastructure.Types.VenueType;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Creates {@link Ticket} entities from {@link CartItem} entries and persists them.
 *
 * Supports SEATED (specific seats), SECTOR (quantity in a sector), and STANDING (quantity).
 */
@Service
public class TicketCreationServiceImpl implements TicketCreationService {

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatmapRepository seatmapRepository;

    /**
     * Creates a new service instance.
     *
     * @param ticketRepository repository for storing tickets
     * @param performanceRepository repository for resolving performances
     * @param seatmapRepository repository for resolving seats/sectors and their prices
     */
    public TicketCreationServiceImpl(
        TicketRepository ticketRepository,
        PerformanceRepository performanceRepository,
        SeatmapRepository seatmapRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.seatmapRepository = seatmapRepository;
    }

    /**
     * Creates and saves tickets for the given order based on cart items.
     *
     * Skips unavailable cart items. For each cart item, resolves the performance and
     * creates one or more tickets depending on venue type and quantity.
     *
     * @param userId authenticated user id
     * @param orderId checkout session id (used as order id)
     * @param cartItems cart items to convert into tickets
     * @return list of created and persisted tickets
     * @throws IllegalStateException if performance/seat/sector data is missing or inconsistent
     */
    @Override
    @Transactional
    public List<Ticket> createTicketsFromCart(long userId, long orderId, List<CartItem> cartItems) {

        List<Ticket> created = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.isUnavailable()) continue;

            Performance perf = performanceRepository.findByPerformanceId(
                cartItem.getPerformance().getPerformanceId()
            );
            if (perf == null) {
                throw new IllegalStateException(
                    "Performance not found: " + cartItem.getPerformance().getPerformanceId()
                );
            }

            VenueType type = perf.getVenueLayout().getType();

            switch (type) {
                case SEATED -> {
                    // Build a lookup map to validate requested seatIds and get their prices.
                    List<PerformanceSeat> perfSeats =
                        seatmapRepository.findSeatsByPerformance(perf.getPerformanceId());

                    Map<Long, PerformanceSeat> seatById = perfSeats.stream()
                        .collect(Collectors.toMap(
                            ps -> ps.getSeat().getSeatId(),
                            ps -> ps,
                            (a, b) -> a
                        ));

                    for (Long seatId : cartItem.getSeatIds()) {
                        PerformanceSeat ps = seatById.get(seatId);
                        if (ps == null) {
                            throw new IllegalStateException(
                                "Seat not found in performance: perf=" + perf.getPerformanceId()
                                    + " seatId=" + seatId
                            );
                        }

                        Ticket t = baseTicket(perf, VenueType.SEATED, userId, orderId);
                        t.setRowNumber(ps.getSeat().getRow());
                        t.setSeatNumber(ps.getSeat().getSeatNumber());
                        t.setPrice(ps.getPrice());
                        created.add(ticketRepository.save(t));
                    }
                }

                case SECTOR -> {
                    // One ticket per quantity, with sector name and sector price.
                    PerformanceSector sector = seatmapRepository.findPerformanceSector(
                        perf.getPerformanceId(),
                        cartItem.getSectorId()
                    );
                    if (sector == null) {
                        throw new IllegalStateException(
                            "Sector not found: perf=" + perf.getPerformanceId()
                                + " sectorId=" + cartItem.getSectorId()
                        );
                    }

                    for (int i = 0; i < cartItem.getQuantity(); i++) {
                        Ticket t = baseTicket(perf, VenueType.SECTOR, userId, orderId);
                        t.setSectorName(sector.getSector().getName());
                        t.setPrice(sector.getPrice());
                        created.add(ticketRepository.save(t));
                    }
                }

                case STANDING -> {
                    // One ticket per quantity, using the performance standing price.
                    Double standingPrice = perf.getStandingPrice();
                    if (standingPrice == null) {
                        throw new IllegalStateException(
                            "Standing price is not configured for performance: " + perf.getPerformanceId()
                        );
                    }

                    for (int i = 0; i < cartItem.getQuantity(); i++) {
                        Ticket t = baseTicket(perf, VenueType.STANDING, userId, orderId);
                        t.setSectorName("Standing");
                        t.setPrice(standingPrice);
                        created.add(ticketRepository.save(t));
                    }
                }
            }
        }

        return created;
    }

    /**
     * Creates a new ticket with fields shared across all venue types.
     *
     * @param perf performance the ticket belongs to
     * @param type venue type (SEATED/SECTOR/STANDING)
     * @param userId ticket owner
     * @param orderId checkout session id (order id)
     * @return initialized ticket instance (not yet persisted)
     */
    private Ticket baseTicket(Performance perf, VenueType type, long userId, long orderId) {
        Ticket t = new Ticket();
        t.setTicketNumber(UUID.randomUUID().toString().replace("-", "").toUpperCase());
        t.setPerformanceId(perf.getPerformanceId());
        t.setEventId(perf.getEvent().getEventId());

        t.setUserId(userId);
        t.setOrderId(orderId);

        t.setVenueType(type);
        t.setCreatedAt(Instant.now());
        t.setCancelled(false);
        return t;
    }
}
