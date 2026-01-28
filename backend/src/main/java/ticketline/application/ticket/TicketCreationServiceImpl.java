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
import ticketline.infrastructure.persistence.ticket.TicketNumberGeneratorService;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Creates {@link Ticket} entities from {@link CartItem} entries and persists them.
 *
 * For each cart item, one or more tickets are created depending on venue type
 * (SEATED / SECTOR / STANDING).
 *
 * Ticket numbers are generated using {@link TicketNumberGeneratorService}
 * to produce human-readable sequential identifiers (e.g. TCK-00000001)
 */
@Service
public class TicketCreationServiceImpl implements TicketCreationService {

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatmapRepository seatmapRepository;
    private final TicketNumberGeneratorService ticketNumberGeneratorService;

    public TicketCreationServiceImpl(
        TicketRepository ticketRepository,
        PerformanceRepository performanceRepository,
        SeatmapRepository seatmapRepository,
        TicketNumberGeneratorService ticketNumberGeneratorService
    ) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.seatmapRepository = seatmapRepository;
        this.ticketNumberGeneratorService = ticketNumberGeneratorService;
    }

    /**
     * Creates and persists tickets for the given order.
     *
     * Unavailable cart items are skipped. For each valid cart item, tickets
     * are created according to the venue layout and requested quantity.
     *
     * @param userId authenticated user id
     * @param orderId checkout session id (order id)
     * @param cartItems cart items to convert into tickets
     * @return list of created tickets
     */
    @Override
    @Transactional
    public List<Ticket> createTicketsFromCart(
        long userId,
        long orderId,
        List<CartItem> cartItems
    ) {

        List<Ticket> created = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.isUnavailable()) {
                continue;
            }
            if(cartItem.getMerch() != null){
                continue;
            }
            Performance perf = performanceRepository.findByPerformanceId(
                cartItem.getPerformance().getPerformanceId()
            );

            if (perf == null) {
                throw new IllegalStateException(
                    "Performance not found: " + cartItem.getPerformance().getPerformanceId()
                );
            }


            if (perf.getVenueLayout() == null) {
                throw new IllegalStateException(
                    "Venue layout not set for performance " + perf.getPerformanceId()
                );
            }
            VenueType type = perf.getVenueLayout().getType();

            switch (type) {

                case SEATED -> createSeatedTickets(
                    created, perf, cartItem, userId, orderId
                );

                case SECTOR -> createSectorTickets(
                    created, perf, cartItem, userId, orderId
                );

                case STANDING -> createStandingTickets(
                    created, perf, cartItem, userId, orderId
                );
            }
        }

        return created;
    }

    /**
     * Creates tickets for seated venues (specific seats).
     */
    private void createSeatedTickets(
        List<Ticket> created,
        Performance perf,
        CartItem cartItem,
        long userId,
        long orderId
    ) {

        List<PerformanceSeat> perfSeats =
            seatmapRepository.findSeatsByPerformance(perf.getPerformanceId());

        Map<Long, PerformanceSeat> seatById = perfSeats.stream()
            .collect(Collectors.toMap(
                ps -> ps.getSeat().getSeatId(),
                ps -> ps
            ));

        for (Long seatId : cartItem.getSeatIds()) {
            PerformanceSeat ps = seatById.get(seatId);
            if (ps == null) {
                throw new IllegalStateException(
                    "Seat not found: perf=" + perf.getPerformanceId()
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

    /**
     * Creates tickets for sector-based venues.
     */
    private void createSectorTickets(
        List<Ticket> created,
        Performance perf,
        CartItem cartItem,
        long userId,
        long orderId
    ) {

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

    /**
     * Creates tickets for standing venues.
     */
    private void createStandingTickets(
        List<Ticket> created,
        Performance perf,
        CartItem cartItem,
        long userId,
        long orderId
    ) {

        Double price = perf.getStandingPrice();
        if (price == null) {
            throw new IllegalStateException(
                "Standing price not configured for performance: "
                    + perf.getPerformanceId()
            );
        }

        for (int i = 0; i < cartItem.getQuantity(); i++) {
            Ticket t = baseTicket(perf, VenueType.STANDING, userId, orderId);
            t.setSectorName("Standing");
            t.setPrice(price);

            created.add(ticketRepository.save(t));
        }
    }

    /**
     * Creates a new ticket with fields common to all venue types.
     *
     * The ticket number is generated via {@link TicketNumberGeneratorService}
     * to ensure uniqueness and a human-readable sequential format
     */
    private Ticket baseTicket(
        Performance perf,
        VenueType type,
        long userId,
        long orderId
    ) {

        Ticket t = new Ticket();

        // Human-readable sequential ticket number (e.g. TCK-00000001)
        t.setTicketNumber(ticketNumberGeneratorService.generateTicketNumber());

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
