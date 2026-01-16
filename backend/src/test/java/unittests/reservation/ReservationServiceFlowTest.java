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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservationServiceFlowTest {

    private JournalService journalService;
    private ReservationRepository reservationRepository;
    private CheckoutService checkoutService;
    private ReservationServiceImpl service;

    @BeforeEach
    void setup() {
        CartService cartService = mock(CartService.class);
        SeatMapService seatMapService = mock(SeatMapService.class);
        journalService = mock(JournalService.class);
        reservationRepository = mock(ReservationRepository.class);
        SeatmapSectorJpaRepository performanceSectorRepository = mock(SeatmapSectorJpaRepository.class);
        SeatmapSeatJpaRepository performanceSeatRepository = mock(SeatmapSeatJpaRepository.class);
        checkoutService = mock(CheckoutService.class);
        service = new ReservationServiceImpl(
            cartService,
            seatMapService,
            journalService,
            reservationRepository,
            performanceSectorRepository,
            performanceSeatRepository,
            checkoutService
        );
    }

    @Test
    void getExpirationDate_returnsReservationExpiry() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        Reservation reservation = new Reservation();
        LocalDateTime expiry = LocalDateTime.now().plusHours(5);
        reservation.setExpiredAt(expiry);

        when(journalService.getTicketInfo(5L)).thenReturn(ticketInfo);
        when(reservationRepository.findReservationByTicketInfo(ticketInfo)).thenReturn(reservation);

        LocalDateTime result = service.getExpirationDate(5L);

        assertEquals(expiry, result);
    }

    @Test
    void buyTicket_throwsWhenTicketMissing() {
        when(journalService.getTicketInfo(1L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.buyTicket(1L, 1L));
    }

    @Test
    void buyTicket_throwsWhenUserMismatch() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(7L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(journalService.getTicketInfo(2L)).thenReturn(ticketInfo);

        assertThrows(IllegalArgumentException.class, () -> service.buyTicket(8L, 2L));
    }

    @Test
    void buyTicket_throwsWhenReservationMissing() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(7L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(journalService.getTicketInfo(2L)).thenReturn(ticketInfo);
        when(reservationRepository.findReservationByTicketInfo(ticketInfo)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.buyTicket(7L, 2L));
    }

    @Test
    void buyTicket_callsCheckoutService() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(7L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(journalService.getTicketInfo(2L)).thenReturn(ticketInfo);
        when(reservationRepository.findReservationByTicketInfo(ticketInfo)).thenReturn(new Reservation());
        when(checkoutService.buyReservedTicket(ticketInfo)).thenReturn(55L);

        long result = service.buyTicket(7L, 2L);

        assertEquals(55L, result);
        verify(checkoutService).buyReservedTicket(ticketInfo);
    }
}
