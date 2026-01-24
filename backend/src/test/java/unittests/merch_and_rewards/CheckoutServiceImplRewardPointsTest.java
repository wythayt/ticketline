package unittests.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.dto.invoice.InvoiceItemDTO;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.*;
import ticketline.application.email.PurchaseEmailService;
import ticketline.application.event.EventService;
import ticketline.application.impl.CheckoutServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.application.pdf.TicketPdfService;
import ticketline.application.ticket.TicketCreationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.infrastructure.pdf.PdfMergeService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CheckoutServiceImplRewardPointsTest {

    @Mock
    CheckoutSessionRepository checkoutSessionRepository;
    @Mock
    CartService cartService;
    @Mock
    CheckoutMapper checkoutMapper;
    @Mock
    SeatMapService seatMapService;
    @Mock
    UserRepository userRepository;

    @Mock
    TicketCreationService ticketCreationService;
    @Mock
    TicketPdfService ticketPdfService;
    @Mock
    InvoiceService invoiceService;
    @Mock
    PurchaseEmailService purchaseEmailService;
    @Mock
    PerformanceRepository performanceRepository;
    @Mock
    PdfMergeService pdfMergeService;
    @Mock
    JournalService journalService;
    @Mock
    JournalMapper journalMapper;
    @Mock
    ReservationRepository reservationRepository;
    @Mock
    MerchService merchService;
    @Mock
    EventService eventService;

    CheckoutServiceImpl service;

    @BeforeEach
    void setup() {
        service = new CheckoutServiceImpl(
            checkoutSessionRepository,
            cartService,
            checkoutMapper,
            seatMapService,
            userRepository,
            ticketCreationService,
            ticketPdfService,
            invoiceService,
            purchaseEmailService,
            performanceRepository,
            pdfMergeService,
            journalService,
            journalMapper,
            reservationRepository,
            merchService,
            eventService
        );
    }

    @Test
    void pay_cartCheckout_appliesRewardPointsSideEffects_andClearsCart() {
        long checkoutId = 100L;
        long userId = 7L;

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("u@x.com");
        when(user.getFirstName()).thenReturn("A");
        when(user.getLastName()).thenReturn("B");

        CheckoutSession session = new CheckoutSession(
            user,
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            0.0,
            CheckoutType.CARTCHECKOUT
        );

        // userCheck() + pay() both call findById(checkoutId)
        when(checkoutSessionRepository.findById(checkoutId)).thenReturn(Optional.of(session));

        // Cart must be non-empty for CARTCHECKOUT
        CartItem cartItem = mock(CartItem.class);
        Performance performance = mock(Performance.class);
        Event event = mock(Event.class);
        when(cartItem.getPerformance()).thenReturn(performance);
        when(cartItem.getQuantity()).thenReturn(1);
        when(performance.getEvent()).thenReturn(event);
        when(event.getPopularityScore()).thenReturn(10);
        when(cartService.getCartItemsByUserId(userId)).thenReturn(List.of(cartItem));

        // Avoid PDF generation loop (no created tickets)
        when(ticketCreationService.createTicketsFromCart(eq(userId), eq(checkoutId), anyList()))
            .thenReturn(List.of());

        // InvoiceDTO is a record => construct real instance (no mocking)
        InvoiceDTO invoiceDto = new InvoiceDTO(
            999L,
            "INV-999",
            checkoutId,
            Instant.now(),
            0.0,
            0.0,
            "A B (u@x.com)",
            "Ticketline",
            List.<InvoiceItemDTO>of()
        );
        when(invoiceService.createInvoice(anyLong(), anyString(), anyList()))
            .thenReturn(invoiceDto);

        // Make invoice PDF + merged tickets safe
        when(invoiceService.getInvoicePdf(anyLong())).thenReturn(new byte[0]);
        when(pdfMergeService.merge(anyList())).thenReturn(new byte[0]);

        // Reward totals used in side effects
        when(cartService.getTotalRewardPoints(userId)).thenReturn(120);
        when(cartService.getTotal(userId)).thenReturn(250.0);

        service.pay(checkoutId, userId, null, null);

        // Key assertions: reward-points logic
        verify(merchService).takePointsFromUser(user, 120);
        verify(merchService).addPointsToUser(user, 250.0);
        verify(cartService).deleteAllTickets(userId);
    }

    @Test
    void pay_reservationCheckout_addsPointsOnly_noTakePoints() {
        long checkoutId = 200L;
        long userId = 7L;

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("u@x.com");
        when(user.getFirstName()).thenReturn("A");
        when(user.getLastName()).thenReturn("B");

        TicketInfo ticketInfo = mock(TicketInfo.class);
        when(ticketInfo.getId()).thenReturn(123L);

        CheckoutSession session = new CheckoutSession(
            user,
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            0.0,
            CheckoutType.RESERVATION
        );
        session.setTicketInfo(ticketInfo);

        when(checkoutSessionRepository.findById(checkoutId)).thenReturn(Optional.of(session));

        CartItem reservedCartItem = mock(CartItem.class);
        Performance reservationPerformance = mock(Performance.class);
        Event reservationEvent = mock(Event.class);
        when(reservedCartItem.getPerformance()).thenReturn(reservationPerformance);
        when(reservedCartItem.getQuantity()).thenReturn(1);
        when(reservationPerformance.getEvent()).thenReturn(reservationEvent);
        when(reservationEvent.getPopularityScore()).thenReturn(10);
        when(journalMapper.ticketInfoToCartItem(ticketInfo)).thenReturn(reservedCartItem);

        when(ticketCreationService.createTicketsFromCart(eq(userId), eq(checkoutId), anyList()))
            .thenReturn(List.of());

        InvoiceDTO invoiceDto = new InvoiceDTO(
            888L,
            "INV-888",
            checkoutId,
            Instant.now(),
            0.0,
            0.0,
            "A B (u@x.com)",
            "Ticketline",
            List.<InvoiceItemDTO>of()
        );
        when(invoiceService.createInvoice(anyLong(), anyString(), anyList()))
            .thenReturn(invoiceDto);

        when(invoiceService.getInvoicePdf(anyLong())).thenReturn(new byte[0]);
        when(pdfMergeService.merge(anyList())).thenReturn(new byte[0]);

        when(cartService.getTotal(userId)).thenReturn(300.0);

        service.pay(checkoutId, userId, null, null);

        verify(merchService, never()).takePointsFromUser(any(), anyInt());
        verify(merchService).addPointsToUser(user, 300.0);
    }
}
