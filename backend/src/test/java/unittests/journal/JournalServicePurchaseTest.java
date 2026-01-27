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
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;

import static org.mockito.Mockito.*;

class JournalServicePurchaseTest {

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
    void addPurchasedTicketToJournal_mapsAndSaves() {
        long userId = 42L;
        long receiptId = 100L;
        CartItem cartItem = mock(CartItem.class);
        TicketInfo ticketInfo = mock(TicketInfo.class);
        User user = mock(User.class);

        when(journalMapper.cartItemToTicketInfo(cartItem, receiptId)).thenReturn(ticketInfo);
        when(userRepository.findById(userId)).thenReturn(user);

        service.addPurchasedTicketToJournal(userId, cartItem, receiptId);

        verify(ticketInfo).setType(JournalItemType.PURCHASED);
        verify(ticketInfo).setUser(user);
        verify(journalRepository).save(ticketInfo);
    }
}
