package unittests.reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.JournalService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.ReservationServiceImpl;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.VenueType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservationServiceReleaseTest {

    private JournalService journalService;
    private ReservationRepository reservationRepository;
    private SeatMapService seatMapService;
    private ReservationServiceImpl service;

    @BeforeEach
    void setup() {
        CartService cartService = mock(CartService.class);
        seatMapService = mock(SeatMapService.class);
        journalService = mock(JournalService.class);
        reservationRepository = mock(ReservationRepository.class);
        SeatmapSectorJpaRepository performanceSectorRepository = mock(SeatmapSectorJpaRepository.class);
        SeatmapSeatJpaRepository performanceSeatRepository = mock(SeatmapSeatJpaRepository.class);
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
    void releaseTicket_throwsWhenTicketMissing() {
        when(journalService.getTicketInfo(9L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.releaseTicket(1L, 9L));
    }

    @Test
    void releaseTicket_throwsWhenUserMismatch() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(5L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(journalService.getTicketInfo(1L)).thenReturn(ticketInfo);

        assertThrows(IllegalArgumentException.class, () -> service.releaseTicket(6L, 1L));

        verifyNoInteractions(seatMapService);
    }

    @Test
    void releaseTicket_releasesStandingAndDeletesReservation() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(5L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(ticketInfo.getId()).thenReturn(12L);
        when(ticketInfo.getQuantity()).thenReturn(3);

        Performance performance = mock(Performance.class);
        when(performance.getPerformanceId()).thenReturn(44L);
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.STANDING);
        when(performance.getVenueLayout()).thenReturn(venueLayout);
        when(ticketInfo.getPerformance()).thenReturn(performance);

        when(journalService.getTicketInfo(12L)).thenReturn(ticketInfo);
        Reservation reservation = new Reservation();
        when(reservationRepository.findReservationByTicketInfo(ticketInfo)).thenReturn(reservation);

        service.releaseTicket(5L, 12L);

        verify(seatMapService).releaseStanding(5L, 44L, 3);
        verify(reservationRepository).delete(reservation);
        verify(journalService).deleteReservationFromJournal(12L);
    }

    @Test
    void releaseTicket_releasesSeats() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(5L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(ticketInfo.getId()).thenReturn(12L);
        when(ticketInfo.getSeatIds()).thenReturn(List.of(1L, 2L));

        Performance performance = mock(Performance.class);
        when(performance.getPerformanceId()).thenReturn(44L);
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.SEATED);
        when(performance.getVenueLayout()).thenReturn(venueLayout);
        when(ticketInfo.getPerformance()).thenReturn(performance);

        when(journalService.getTicketInfo(12L)).thenReturn(ticketInfo);

        service.releaseTicket(5L, 12L);

        verify(seatMapService).releaseSeat(5L, 44L, 1L);
        verify(seatMapService).releaseSeat(5L, 44L, 2L);
        verify(journalService).deleteReservationFromJournal(12L);
    }

    @Test
    void releaseTicket_releasesSector() {
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(5L);
        when(ticketInfo.getUser()).thenReturn(owner);
        when(ticketInfo.getId()).thenReturn(12L);
        when(ticketInfo.getQuantity()).thenReturn(4);
        when(ticketInfo.getSectorId()).thenReturn(99L);

        Performance performance = mock(Performance.class);
        when(performance.getPerformanceId()).thenReturn(44L);
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.SECTOR);
        when(performance.getVenueLayout()).thenReturn(venueLayout);
        when(ticketInfo.getPerformance()).thenReturn(performance);

        when(journalService.getTicketInfo(12L)).thenReturn(ticketInfo);

        service.releaseTicket(5L, 12L);

        verify(seatMapService).releaseSector(5L, 44L, 99L, 4);
        verify(journalService).deleteReservationFromJournal(12L);
    }
}
