package ticketline.application.impl;

import org.springframework.stereotype.Component;
import ticketline.application.CartService;
import ticketline.application.JournalService;
import ticketline.application.ReservationService;
import ticketline.application.SeatMapService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.ReservationRepository;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationServiceImpl implements ReservationService {

    private final CartService cartService;
    private final SeatMapService seatMapService;
    private final JournalService journalService;
    private final ReservationRepository reservationRepository;


    public ReservationServiceImpl(CartService cartService, SeatMapService seatMapService, JournalService journalService,
                                  ReservationRepository reservationRepository) {
        this.cartService = cartService;
        this.seatMapService = seatMapService;
        this.journalService = journalService;
        this.reservationRepository = reservationRepository;

    }

    @Override
    public void reserveTickets(User user) {
        Long userId = user.getId();
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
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
                    break;

                case SEATED:
                    for (Long seatId : cartItem.getSeatIds()) {
                        seatMapService.buySeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                    }
                    ticketInfo.setSeatIds(cartItem.getSeatIds());
                    break;

                case SECTOR:
                    seatMapService.buySector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                    ticketInfo.setSectorId(cartItem.getSectorId());
                    ticketInfo.setQuantity(cartItem.getQuantity());
                    break;

            }
            journalService.addReservationToJournal(ticketInfo);

            Reservation reservation = new Reservation();
            reservation.setUser(user);
            reservation.setTicketInfo(ticketInfo);
            reservation.setExpiredAt(LocalDateTime.now().minusDays(1));
            reservationRepository.save(reservation);

        }
    }

    @Override
    public void releaseTicket(long userIdToCheck, long ticketInfoId) {

        TicketInfo ticketInfo = journalService.getTicketInfo(ticketInfoId);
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

        journalService.deleteReservationFromJournal(ticketInfo.getId());
        reservationRepository.delete(reservationRepository.findReservationByTicketInfo(ticketInfo));
    }

    @Override
    public LocalDateTime getExpirationDate(long ticketInfoId) {
        TicketInfo ticketInfo = journalService.getTicketInfo(ticketInfoId);
        Reservation reservation = reservationRepository.findReservationByTicketInfo(ticketInfo);
        return reservation.getExpiredAt();
    }

    @Override
    public void buyTicket(long userId, long reservationId) {


    }
}
