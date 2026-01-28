package unittests.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.invoice.CancellationInvoiceDTO;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.event.EventService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.JournalServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class JournalServiceCancelTest {

    private JournalRepository journalRepository;
    private SeatMapService seatMapService;
    private InvoiceService invoiceService;
    private JournalServiceImpl service;

    @BeforeEach
    void setup() {
        JournalMapper journalMapper = mock(JournalMapper.class);
        journalRepository = mock(JournalRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        seatMapService = mock(SeatMapService.class);
        invoiceService = mock(InvoiceService.class);
        CheckoutSessionRepository checkoutSessionRepository = mock(CheckoutSessionRepository.class);
        MerchService merchService = mock(MerchService.class);
        SeatmapSeatJpaRepository seatmapSeatJpaRepository = mock(SeatmapSeatJpaRepository.class);
        SeatmapSectorJpaRepository seatmapSectorJpaRepository = mock(SeatmapSectorJpaRepository.class);
        EventService eventService = mock(EventService.class);
        service = new JournalServiceImpl(
            journalMapper,
            journalRepository,
            userRepository,
            seatMapService,
            invoiceService,
            checkoutSessionRepository,
            merchService,
            seatmapSeatJpaRepository,
            seatmapSectorJpaRepository,
            eventService
        );
    }

    @Test
    void cancelTicket_throwsWhenPerformanceTooSoon() {
        long userId = 7L;
        long ticketId = 33L;
        TicketInfo ticket = buildTicketInfo(userId, LocalDateTime.now().plusHours(23), VenueType.STANDING);

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);

        assertThrows(IllegalArgumentException.class, () -> service.cancelTicket(userId, ticketId));

        verify(journalRepository, never()).save(any());
        verify(seatMapService, never()).releaseStanding(anyLong(), anyLong(), anyInt());
        verify(invoiceService, never()).createCancellationInvoice(anyLong());
    }

    @Test
    void cancelTicket_throwsWhenUserDoesNotOwnTicket() {
        long ticketId = 33L;
        long ownerId = 7L;
        long requesterId = 8L;
        TicketInfo ticket = buildTicketInfo(ownerId, LocalDateTime.now().plusHours(26), VenueType.STANDING);

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);

        assertThrows(IllegalArgumentException.class, () -> service.cancelTicket(requesterId, ticketId));

        verify(journalRepository, never()).save(any());
        verify(seatMapService, never()).releaseStanding(anyLong(), anyLong(), anyInt());
    }

    @Test
    void cancelTicket_releasesStandingAndMarksCanceled() {
        long userId = 7L;
        long ticketId = 33L;
        TicketInfo ticket = buildTicketInfo(userId, LocalDateTime.now().plusHours(26), VenueType.STANDING);
        ticket.setQuantity(3);
        ticket.setReceiptId(0L);

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);

        service.cancelTicket(userId, ticketId);

        assertEquals(JournalItemType.CANCELED, ticket.getType());
        verify(journalRepository).save(ticket);
        verify(seatMapService).releaseStanding(userId, ticket.getPerformance().getPerformanceId(), 3);
    }

    @Test
    void cancelTicket_releasesSeatsAndMarksCanceled() {
        long userId = 7L;
        long ticketId = 33L;
        TicketInfo ticket = buildTicketInfo(userId, LocalDateTime.now().plusHours(26), VenueType.SEATED);
        ticket.setSeatIds(List.of(11L, 12L));
        ticket.setReceiptId(0L);

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);

        service.cancelTicket(userId, ticketId);

        assertEquals(JournalItemType.CANCELED, ticket.getType());
        verify(journalRepository).save(ticket);
        verify(seatMapService).releaseSeat(userId, ticket.getPerformance().getPerformanceId(), 11L);
        verify(seatMapService).releaseSeat(userId, ticket.getPerformance().getPerformanceId(), 12L);
    }

    @Test
    void cancelTicket_releasesSectorAndMarksCanceled() {
        long userId = 7L;
        long ticketId = 33L;
        TicketInfo ticket = buildTicketInfo(userId, LocalDateTime.now().plusHours(26), VenueType.SECTOR);
        ticket.setQuantity(4);
        ticket.setSectorId(55L);
        ticket.setReceiptId(0L);

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);

        service.cancelTicket(userId, ticketId);

        assertEquals(JournalItemType.CANCELED, ticket.getType());
        verify(journalRepository).save(ticket);
        verify(seatMapService).releaseSector(userId, ticket.getPerformance().getPerformanceId(), 55L, 4);
    }

    @Test
    void cancelTicket_createsCancellationInvoiceWhenReceiptPresent() {
        long userId = 7L;
        long ticketId = 33L;
        TicketInfo ticket = buildTicketInfo(userId, LocalDateTime.now().plusHours(26), VenueType.STANDING);
        ticket.setReceiptId(10L);
        ticket.setQuantity(1);

        CancellationInvoiceDTO cancellation = new CancellationInvoiceDTO(
            55L,
            "CIN-2024-000001",
            10L,
            "INV-2024-000010",
            Instant.now(),
            10.0,
            0.0,
            "Customer",
            "Seller",
            List.of()
        );

        when(journalRepository.findTicketInfoById(ticketId)).thenReturn(ticket);
        when(invoiceService.createCancellationInvoice(10L)).thenReturn(cancellation);

        service.cancelTicket(userId, ticketId);

        assertEquals(55L, ticket.getReceiptId());
        verify(invoiceService).createCancellationInvoice(10L);
        verify(invoiceService).getCancellationInvoicePdf(55L);
    }

    private TicketInfo buildTicketInfo(long userId, LocalDateTime dateTime, VenueType venueType) {
        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setPerformance(buildPerformance(dateTime, venueType));
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        ticketInfo.setUser(user);
        ticketInfo.setQuantity(1);
        ticketInfo.setSeatIds(List.of(1L));
        ticketInfo.setSectorId(1L);
        return ticketInfo;
    }

    private Performance buildPerformance(LocalDateTime dateTime, VenueType venueType) {
        Performance performance = new Performance();
        Event event = new Event();
        event.setPopularityScore(10);
        performance.setEvent(event);
        performance.setDate(dateTime.toLocalDate());
        performance.setTime(dateTime.toLocalTime());
        performance.setPerformanceId(321L);
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(venueType);
        performance.setVenueLayout(venueLayout);
        return performance;
    }
}
