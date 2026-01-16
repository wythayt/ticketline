package unittests.reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.JournalService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.ReservationServiceImpl;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;

import java.util.List;

import static org.mockito.Mockito.*;

class ReservationServiceExpirationTest {

    private ReservationRepository reservationRepository;
    private ReservationServiceImpl service;

    @BeforeEach
    void setup() {
        CartService cartService = mock(CartService.class);
        SeatMapService seatMapService = mock(SeatMapService.class);
        JournalService journalService = mock(JournalService.class);
        reservationRepository = mock(ReservationRepository.class);
        SeatmapSectorJpaRepository performanceSectorRepository = mock(SeatmapSectorJpaRepository.class);
        SeatmapSeatJpaRepository performanceSeatRepository = mock(SeatmapSeatJpaRepository.class);
        CheckoutService checkoutService = mock(CheckoutService.class);
        service = spy(new ReservationServiceImpl(
            cartService,
            seatMapService,
            journalService,
            reservationRepository,
            performanceSectorRepository,
            performanceSeatRepository,
            checkoutService
        ));
    }

    @Test
    void checkReservationsExpiration_releasesEachReservation() {
        Reservation reservation1 = buildReservation(1L, 10L);
        Reservation reservation2 = buildReservation(2L, 20L);

        when(reservationRepository.findReservationsByPerformanceDateTimeBetween(
            any(), any(), any(), any()
        )).thenReturn(List.of(reservation1, reservation2));

        doNothing().when(service).releaseTicket(anyLong(), anyLong());

        service.checkReservationsExpiration();

        verify(service).releaseTicket(1L, 10L);
        verify(service).releaseTicket(2L, 20L);
    }

    private Reservation buildReservation(long userId, long ticketInfoId) {
        Reservation reservation = new Reservation();
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(ticketInfo.getUser()).thenReturn(user);
        when(ticketInfo.getId()).thenReturn(ticketInfoId);
        reservation.setTicketInfo(ticketInfo);
        reservation.setUser(user);
        return reservation;
    }
}
