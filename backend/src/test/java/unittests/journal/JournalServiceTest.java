package unittests.journal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.SeatMapService;
import ticketline.application.impl.JournalServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class JournalServiceTest {

    private JournalMapper journalMapper;
    private JournalRepository journalRepository;
    private UserRepository userRepository;
    private SeatMapService seatMapService;
    private InvoiceService invoiceService;
    private PerformanceRepository performanceRepository;
    private CheckoutSessionRepository checkoutSessionRepository;
    private JournalServiceImpl service;

    @BeforeEach
    void setUp() {
        journalMapper = mock(JournalMapper.class);
        journalRepository = mock(JournalRepository.class);
        userRepository = mock(UserRepository.class);
        seatMapService = mock(SeatMapService.class);
        invoiceService = mock(InvoiceService.class);
        performanceRepository = mock(PerformanceRepository.class);
        checkoutSessionRepository = mock(CheckoutSessionRepository.class);

        service = new JournalServiceImpl(
            journalMapper,
            journalRepository,
            userRepository,
            seatMapService,
            invoiceService,
            checkoutSessionRepository
        );
    }

    @Test
    void refreshTicketStatuses_marksPurchasedTicketAsPastWhenPerformanceIsInPast() {
        long userId = 5L;
        long receiptId = 100L;

        Performance performance = new Performance();
        performance.setDate(LocalDate.now().plusDays(2));
        when(performanceRepository.save(performance)).thenReturn(performance);
        performanceRepository.save(performance);

        CartItem cartItem = new CartItem();
        cartItem.setPerformance(performance);
        cartItem.setQuantity(1);

        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setPerformance(performance);
        ticketInfo.setQuantity(1);

        when(journalMapper.cartItemToTicketInfo(cartItem, receiptId))
            .thenReturn(ticketInfo);
        when(userRepository.findById(userId)).thenReturn(mock(User.class));

        service.addPurchasedTicketToJournal(userId, cartItem, receiptId);

        assertEquals(JournalItemType.PURCHASED, ticketInfo.getType());

        performance.setDate(LocalDate.now().minusDays(1));

        when(journalRepository.findTicketInfosByType(JournalItemType.PAST))
            .thenReturn(List.of(ticketInfo));

        clearInvocations(journalRepository);
        service.refreshTicketStatuses();

        assertEquals(JournalItemType.PAST, ticketInfo.getType());
        verify(journalRepository).save(ticketInfo);
        verify(performanceRepository).save(performance);
    }
}
