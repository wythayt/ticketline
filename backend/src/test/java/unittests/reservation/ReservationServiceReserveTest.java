package unittests.reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.JournalService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.ReservationServiceImpl;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservationServiceReserveTest {

    private CartService cartService;
    private SeatMapService seatMapService;
    private JournalService journalService;
    private ReservationRepository reservationRepository;
    private SeatmapSectorJpaRepository performanceSectorRepository;
    private SeatmapSeatJpaRepository performanceSeatRepository;
    private ReservationServiceImpl service;

    @BeforeEach
    void setup() {
        cartService = mock(CartService.class);
        seatMapService = mock(SeatMapService.class);
        journalService = mock(JournalService.class);
        reservationRepository = mock(ReservationRepository.class);
        performanceSectorRepository = mock(SeatmapSectorJpaRepository.class);
        performanceSeatRepository = mock(SeatmapSeatJpaRepository.class);
        CheckoutService checkoutService = mock(CheckoutService.class);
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
    void reserveTickets_throwsWhenLimitExceeded() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(cartService.getTotalQuantity(7L)).thenReturn(8);
        when(reservationRepository.countReservationsByUserId(7L)).thenReturn(3);

        assertThrows(IllegalArgumentException.class, () -> service.reserveTickets(user));

        verify(cartService, never()).getCartItemsByUserId(anyLong());
        verifyNoInteractions(seatMapService, journalService);
    }

    @Test
    void reserveTickets_standingMapsReservationAndSaves() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(cartService.getTotalQuantity(1L)).thenReturn(2);
        when(reservationRepository.countReservationsByUserId(1L)).thenReturn(0);

        Performance performance = buildPerformance(VenueType.STANDING);
        performance.setStandingPrice(20.0);
        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setQuantity(2);

        when(cartService.getCartItemsByUserId(1L)).thenReturn(List.of(cartItem));

        service.reserveTickets(user);

        verify(seatMapService).buyStanding(1L, performance.getPerformanceId(), 2);
        verify(cartService).deleteAllTickets(1L);

        ArgumentCaptor<TicketInfo> ticketCaptor = ArgumentCaptor.forClass(TicketInfo.class);
        verify(journalService).addReservationToJournal(ticketCaptor.capture());
        TicketInfo ticket = ticketCaptor.getValue();

        assertEquals(JournalItemType.RESERVATION, ticket.getType());
        assertEquals(user, ticket.getUser());
        assertEquals(performance, ticket.getPerformance());
        assertEquals(2, ticket.getQuantity());
        assertEquals(40.0, ticket.getReservationPrice());

        ArgumentCaptor<Reservation> reservationCaptor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository).save(reservationCaptor.capture());
        Reservation reservation = reservationCaptor.getValue();
        LocalDateTime expectedExpiry = LocalDateTime.of(performance.getDate(), performance.getTime()).minusHours(24);
        assertEquals(expectedExpiry, reservation.getExpiredAt());
    }

    @Test
    void reserveTickets_seatedCalculatesPriceFromSeats() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(2L);
        when(cartService.getTotalQuantity(2L)).thenReturn(2);
        when(reservationRepository.countReservationsByUserId(2L)).thenReturn(0);

        Performance performance = buildPerformance(VenueType.SEATED);
        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setSeatIds(List.of(11L, 12L));

        PerformanceSeat seat11 = new PerformanceSeat();
        seat11.setPrice(10.0);
        PerformanceSeat seat12 = new PerformanceSeat();
        seat12.setPrice(15.0);

        when(cartService.getCartItemsByUserId(2L)).thenReturn(List.of(cartItem));
        when(performanceSeatRepository.findSeat(performance.getPerformanceId(), 11L)).thenReturn(seat11);
        when(performanceSeatRepository.findSeat(performance.getPerformanceId(), 12L)).thenReturn(seat12);

        service.reserveTickets(user);

        verify(seatMapService).buySeat(2L, performance.getPerformanceId(), 11L);
        verify(seatMapService).buySeat(2L, performance.getPerformanceId(), 12L);

        ArgumentCaptor<TicketInfo> ticketCaptor = ArgumentCaptor.forClass(TicketInfo.class);
        verify(journalService).addReservationToJournal(ticketCaptor.capture());
        TicketInfo ticket = ticketCaptor.getValue();

        assertEquals(2, ticket.getQuantity());
        assertEquals(25.0, ticket.getReservationPrice());
        assertEquals(List.of(11L, 12L), ticket.getSeatIds());
    }

    @Test
    void reserveTickets_sectorCalculatesPriceFromSector() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(3L);
        when(cartService.getTotalQuantity(3L)).thenReturn(3);
        when(reservationRepository.countReservationsByUserId(3L)).thenReturn(0);

        Performance performance = buildPerformance(VenueType.SECTOR);
        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setSectorId(50L);
        cartItem.setQuantity(3);

        PerformanceSector sector = new PerformanceSector();
        sector.setPrice(12.5);

        when(cartService.getCartItemsByUserId(3L)).thenReturn(List.of(cartItem));
        when(performanceSectorRepository.findSector(performance.getPerformanceId(), 50L)).thenReturn(sector);

        service.reserveTickets(user);

        verify(seatMapService).buySector(3L, performance.getPerformanceId(), 50L, 3);

        ArgumentCaptor<TicketInfo> ticketCaptor = ArgumentCaptor.forClass(TicketInfo.class);
        verify(journalService).addReservationToJournal(ticketCaptor.capture());
        TicketInfo ticket = ticketCaptor.getValue();

        assertEquals(3, ticket.getQuantity());
        assertEquals(37.5, ticket.getReservationPrice());
        assertEquals(50L, ticket.getSectorId());
    }

    @Test
    void reserveTickets_skipsUnavailableCartItems() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(4L);
        when(cartService.getTotalQuantity(4L)).thenReturn(1);
        when(reservationRepository.countReservationsByUserId(4L)).thenReturn(0);

        Performance performance = buildPerformance(VenueType.STANDING);
        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setQuantity(1);
        cartItem.unavailable(true);

        when(cartService.getCartItemsByUserId(4L)).thenReturn(List.of(cartItem));

        service.reserveTickets(user);

        verifyNoInteractions(seatMapService, journalService);
        verify(reservationRepository, never()).save(any());
        verify(cartService, never()).deleteAllTickets(4L);
    }

    private Performance buildPerformance(VenueType type) {
        Performance performance = new Performance();
        performance.setPerformanceId(77L);
        performance.setDate(LocalDate.now().plusDays(3));
        performance.setTime(LocalTime.of(20, 0));
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(type);
        performance.setVenueLayout(venueLayout);
        return performance;
    }
}
