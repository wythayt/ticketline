package unittests.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.event.EventService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.impl.JournalServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.CartItem;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.*;

class JournalServiceMaintenanceTest {

    private JournalMapper journalMapper;
    private JournalRepository journalRepository;
    private UserRepository userRepository;
    private JournalServiceImpl service;

    @BeforeEach
    void setup() {
        journalMapper = mock(JournalMapper.class);
        journalRepository = mock(JournalRepository.class);
        userRepository = mock(UserRepository.class);
        SeatMapService seatMapService = mock(SeatMapService.class);
        InvoiceService invoiceService = mock(InvoiceService.class);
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
    void refreshTicketStatuses_updatesTicketsToPast() {
        TicketInfo ticket = buildTicketInfo(LocalDateTime.now().minusDays(1));

        when(journalRepository.findTicketInfosByType(JournalItemType.PURCHASED))
            .thenReturn(List.of(ticket));

        service.refreshTicketStatuses();

        assertEquals(JournalItemType.PAST, ticket.getType());
        verify(journalRepository).save(ticket);
    }

    @Test
    void refreshTicketStatuses_marksPurchasedTicketAsPastWhenPerformanceIsInPast() {
        long userId = 5L;
        long receiptId = 100L;

        Performance performance = buildPerformance(LocalDateTime.now().plusDays(2));

        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setPerformance(performance);
        ticketInfo.setQuantity(1);

        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setQuantity(1);

        when(journalMapper.cartItemToTicketInfo(cartItem, receiptId))
            .thenReturn(ticketInfo);
        when(userRepository.findById(userId)).thenReturn(mock(User.class));

        service.addPurchasedTicketToJournal(userId, cartItem, receiptId);

        assertEquals(JournalItemType.PURCHASED, ticketInfo.getType());

        performance.setDate(LocalDateTime.now().minusDays(1).toLocalDate());
        when(journalRepository.findTicketInfosByType(JournalItemType.PURCHASED))
            .thenReturn(List.of(ticketInfo));

        clearInvocations(journalRepository);
        service.refreshTicketStatuses();

        assertEquals(JournalItemType.PAST, ticketInfo.getType());
        verify(journalRepository).save(ticketInfo);
    }

    @Test
    void refreshTicketStatuses_fallsBackToPastWhenPurchasedEmpty() {
        TicketInfo ticket = buildTicketInfo(LocalDateTime.now().minusDays(1));

        when(journalRepository.findTicketInfosByType(JournalItemType.PURCHASED))
            .thenReturn(List.of());
        when(journalRepository.findTicketInfosByType(JournalItemType.PAST))
            .thenReturn(List.of(ticket));

        service.refreshTicketStatuses();

        verify(journalRepository).findTicketInfosByType(JournalItemType.PAST);
        verify(journalRepository).save(ticket);
    }

    @Test
    void addReservationToJournal_savesTicket() {
        TicketInfo ticket = mock(TicketInfo.class);

        service.addReservationToJournal(ticket);

        verify(journalRepository).save(ticket);
    }

    @Test
    void deleteReservationFromJournal_deletesTicket() {
        service.deleteReservationFromJournal(123L);

        verify(journalRepository).deleteById(123L);
    }

    private TicketInfo buildTicketInfo(LocalDateTime dateTime) {
        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setPerformance(buildPerformance(dateTime));
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        ticketInfo.setUser(user);
        ticketInfo.setQuantity(1);
        ticketInfo.setSeatIds(List.of(1L));
        ticketInfo.setSectorId(1L);
        return ticketInfo;
    }

    private Performance buildPerformance(LocalDateTime dateTime) {
        Performance performance = new Performance();
        performance.setDate(dateTime.toLocalDate());
        performance.setTime(dateTime.toLocalTime());
        performance.setPerformanceId(321L);
        VenueLayout venueLayout = new VenueLayout();
        venueLayout.setType(VenueType.STANDING);
        performance.setVenueLayout(venueLayout);
        return performance;
    }
}
