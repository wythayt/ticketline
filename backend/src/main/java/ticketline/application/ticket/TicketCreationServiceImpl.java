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
 * Default implementation of {@link TicketCreationService}.
 *
 * Creates ticket entities from cart items depending on the venue type
 * (SEATED, SECTOR, STANDING) and persists them in the database.
 */
@Service
public class TicketCreationServiceImpl implements  TicketCreationService {

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatmapRepository seatmapRepository;

    public TicketCreationServiceImpl(
        TicketRepository ticketRepository,
        PerformanceRepository performanceRepository,
        SeatmapRepository seatmapRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.seatmapRepository = seatmapRepository;
    }

    @Override
    @Transactional
    public List<Ticket> createTicketsFromCart(long userId, List<CartItem> cartItems) {

        List<Ticket> created = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.isUnavailable()) continue;

            Performance perf = performanceRepository.findByPerformanceId(
                cartItem.getPerformance().getPerformanceId()
            );
            if (perf == null) {
                throw new IllegalStateException("Performance not found: " + cartItem.getPerformance().getPerformanceId());
            }

            VenueType type = perf.getVenueLayout().getType();

            switch (type) {
                case SEATED -> {
                    List<PerformanceSeat> perfSeats = seatmapRepository.findSeatsByPerformance(perf.getPerformanceId());
                    Map<Long, PerformanceSeat> seatById = perfSeats.stream()
                        .collect(Collectors.toMap(
                            ps -> ps.getSeat().getSeatId(),
                            ps -> ps,
                            (a, b) -> a
                        ));

                    for (Long seatId : cartItem.getSeatIds()) {
                        PerformanceSeat ps = seatById.get(seatId);
                        if (ps == null) {
                            throw new IllegalStateException("Seat not found in performance: perf=" + perf.getPerformanceId() + " seatId=" + seatId);
                        }

                        Ticket t = baseTicket(perf, VenueType.SEATED);
                        t.setRowNumber(ps.getSeat().getRow());
                        t.setSeatNumber(ps.getSeat().getSeatNumber());
                        t.setPrice(ps.getPrice());
                        created.add(ticketRepository.save(t));
                    }
                }

                case SECTOR -> {
                    PerformanceSector sector = seatmapRepository.findPerformanceSector(
                        perf.getPerformanceId(),
                        cartItem.getSectorId()
                    );
                    if (sector == null) {
                        throw new IllegalStateException("Sector not found: perf=" + perf.getPerformanceId() + " sectorId=" + cartItem.getSectorId());
                    }

                    for (int i = 0; i < cartItem.getQuantity(); i++) {
                        Ticket t = baseTicket(perf, VenueType.SECTOR);
                        t.setSectorName(sector.getSector().getName());
                        t.setPrice(sector.getPrice());
                        created.add(ticketRepository.save(t));
                    }
                }

                case STANDING -> {
                    double price = perf.getStandingPrice() != null ? perf.getStandingPrice() : 0.0;

                    for (int i = 0; i < cartItem.getQuantity(); i++) {
                        Ticket t = baseTicket(perf, VenueType.STANDING);
                        t.setSectorName("Standing");
                        t.setPrice(price);
                        created.add(ticketRepository.save(t));
                    }
                }
            }
        }

        return created;
    }


    /**
     * Creates a base ticket instance with common fields populated.
     *
     * <p>Specific seat, sector and price information is filled
     * depending on the venue type.</p>
     *
     * @param perf performance the ticket belongs to
     * @param type venue type of the ticket
     * @return initialized ticket entity
     */
    private Ticket baseTicket(Performance perf, VenueType type) {
        Ticket t = new Ticket();
        t.setTicketNumber(UUID.randomUUID().toString().replace("-", "").toUpperCase());
        t.setPerformanceId(perf.getPerformanceId());


        t.setEventId(perf.getEvent().getEventId());

        t.setVenueType(type);
        t.setCreatedAt(Instant.now());
        t.setIsCancelled(false);
        return t;
    }
}
