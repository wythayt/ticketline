package ticketline.application.impl;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.JournalService;
import ticketline.application.ReservationService;
import ticketline.application.SeatMapService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReservationServiceImpl implements ReservationService {

    private final CartService cartService;
    private final SeatMapService seatMapService;
    private final JournalService journalService;
    private final ReservationRepository reservationRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final CheckoutService checkoutService;


    public ReservationServiceImpl(CartService cartService, SeatMapService seatMapService, JournalService journalService,
                                  ReservationRepository reservationRepository, SeatmapSectorJpaRepository performanceSectorRepository, SeatmapSeatJpaRepository performanceSeatRepository, CheckoutService checkoutService) {
        this.cartService = cartService;
        this.seatMapService = seatMapService;
        this.journalService = journalService;
        this.reservationRepository = reservationRepository;
        this.performanceSectorRepository = performanceSectorRepository;
        this.performanceSeatRepository = performanceSeatRepository;
        this.checkoutService = checkoutService;

    }

    @Override
    @Transactional
    public void reserveTickets(User user) {
        Long userId = user.getId();
        List<CartItem> cartItems = new ArrayList<>(cartService.getCartItemsByUserId(userId));
        for (CartItem cartItem : cartItems) {

            TicketInfo ticketInfo = new TicketInfo();
            ticketInfo.setUser(user);
            ticketInfo.setPerformance(cartItem.getPerformance());
            ticketInfo.setType(JournalItemType.RESERVATION);


            if (cartItem.isUnavailable()) {
                continue;
            }
            VenueType type = cartItem.getPerformance().getVenueLayout().getType();

            switch (type) {
                case STANDING:
                    seatMapService.buyStanding(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getQuantity());
                    ticketInfo.setQuantity(cartItem.getQuantity());
                    ticketInfo.setReservationPrice(cartItem.getQuantity() * cartItem.getPerformance().getStandingPrice());
                    break;

                case SEATED:
                    double price = 0;
                    for (Long seatId : cartItem.getSeatIds()) {
                        seatMapService.buySeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                        price += performanceSeatRepository.findSeat(cartItem.getPerformance().getPerformanceId(), seatId).getPrice();
                    }
                    ticketInfo.setSeatIds(cartItem.getSeatIds());
                    ticketInfo.setReservationPrice(price);
                    break;

                case SECTOR:
                    seatMapService.buySector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                    ticketInfo.setSectorId(cartItem.getSectorId());
                    ticketInfo.setQuantity(cartItem.getQuantity());
                    PerformanceSector performanceSector = performanceSectorRepository.findSector(cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId());
                    ticketInfo.setReservationPrice(cartItem.getQuantity() * performanceSector.getPrice());
                    break;

            }
            journalService.addReservationToJournal(ticketInfo);

            Reservation reservation = new Reservation();
            reservation.setUser(user);
            reservation.setTicketInfo(ticketInfo);
            reservation.setExpiredAt(LocalDateTime.now().minusDays(1));
            reservationRepository.save(reservation);

            cartService.deleteAllTickets(userId);
        }
    }

    @Override
    public void releaseTicket(long userIdToCheck, long ticketInfoId) {

        TicketInfo ticketInfo = journalService.getTicketInfo(ticketInfoId);
        if (ticketInfo == null) {
            throw new IllegalArgumentException("Reservation ticket not found.");
        }
        Long userId = ticketInfo.getUser().getId();
        if (userIdToCheck != userId) {
            throw new IllegalArgumentException("User ID does not match the ticket info owner.");
        }

        VenueType type = ticketInfo.getPerformance().getVenueLayout().getType();
        Long performanceId = ticketInfo.getPerformance().getPerformanceId();

        switch (type) {
            case STANDING:
                seatMapService.releaseStanding(userId, performanceId, ticketInfo.getQuantity());
                break;

            case SEATED:
                for (Long seatId : ticketInfo.getSeatIds()) {
                    seatMapService.releaseSeat(userId, performanceId, seatId);
                }
                break;

            case SECTOR:
                seatMapService.releaseSector(userId, performanceId, ticketInfo.getSectorId(), ticketInfo.getQuantity());
                break;
        }

        Reservation reservation = reservationRepository.findReservationByTicketInfo(ticketInfo);
        if (reservation != null) {
            reservationRepository.delete(reservation);
        }
        journalService.deleteReservationFromJournal(ticketInfo.getId());
    }

    @Override
    public LocalDateTime getExpirationDate(long ticketInfoId) {
        TicketInfo ticketInfo = journalService.getTicketInfo(ticketInfoId);
        Reservation reservation = reservationRepository.findReservationByTicketInfo(ticketInfo);
        return reservation.getExpiredAt();
    }

    @Override
    public long buyTicket(long userId, long ticketId) {
        TicketInfo ticketInfo = journalService.getTicketInfo(ticketId);
        if (ticketInfo == null) {
            throw new IllegalArgumentException("Reservation ticket not found.");
        }
        if (ticketInfo.getUser().getId() != userId) {
            throw new IllegalArgumentException("User ID does not match the reservation owner.");
        }

        Reservation reservation = reservationRepository.findReservationByTicketInfo(ticketInfo);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found.");
        }

        return checkoutService.buyReservedTicket(ticketInfo);
    }

}
