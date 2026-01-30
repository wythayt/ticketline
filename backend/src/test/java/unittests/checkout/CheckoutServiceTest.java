package unittests.checkout;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.dto.invoice.InvoiceDTO;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.CartService;
import ticketline.application.JournalService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.event.EventService;
import ticketline.application.email.PurchaseEmailService;
import ticketline.application.impl.CheckoutServiceImpl;
import ticketline.application.invoice.InvoiceService;
import ticketline.application.pdf.TicketPdfService;
import ticketline.application.ticket.TicketCreationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.ReservationRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.pdf.PdfMergeService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock private CheckoutSessionRepository checkoutSessionRepository;
    @Mock private CartService cartService;
    @Mock private CheckoutMapper checkoutMapper;

    // --- missing dependencies of CheckoutServiceImpl constructor ---
    @Mock private SeatMapService seatMapService;
    @Mock private UserRepository userRepository;
    @Mock private TicketCreationService ticketCreationService;
    @Mock private TicketPdfService ticketPdfService;
    @Mock private InvoiceService invoiceService;
    @Mock private PurchaseEmailService purchaseEmailService;
    @Mock private PerformanceRepository performanceRepository;
    @Mock private PdfMergeService pdfMergeService;
    @Mock private JournalService journalService;
    @Mock private JournalMapper journalMapper;
    @Mock private ReservationRepository reservationRepository;
    @Mock private MerchService merchService;
    @Mock private EventService eventService;

    @InjectMocks
    private CheckoutServiceImpl checkoutService;

    @Test
    void pay_openCheckout_marksPaid_andClearsCart() {
        // --- given ---
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(user.getFirstName()).thenReturn("John");
        when(user.getLastName()).thenReturn("Doe");

        CheckoutSession checkoutSession = mock(CheckoutSession.class);
        when(checkoutSession.getUser()).thenReturn(user);
        when(checkoutSession.getStatus()).thenReturn(CheckoutStatus.OPEN);
        when(checkoutSession.getCheckoutType()).thenReturn(CheckoutType.CARTCHECKOUT);

        when(checkoutSessionRepository.findById(5L)).thenReturn(Optional.of(checkoutSession));

        // Cart must NOT be empty, otherwise pay() throws "Cart is empty"
        CartItem cartItem = mock(CartItem.class);
        Performance cartPerformance = mock(Performance.class);
        Event event = mock(Event.class);
        when(cartItem.getPerformance()).thenReturn(cartPerformance);
        when(cartItem.getQuantity()).thenReturn(1);
        when(cartPerformance.getEvent()).thenReturn(event);
        when(event.getPopularityScore()).thenReturn(10);
        when(cartService.getCartItemsByUserId(1L)).thenReturn(List.of(cartItem));

        // --- ticket creation ---
        ticketline.domain.model.Ticket ticket = mock(ticketline.domain.model.Ticket.class);
        when(ticket.getPerformanceId()).thenReturn(100L);

        when(ticketCreationService.createTicketsFromCart(eq(1L), eq(5L), anyList()))
            .thenReturn(List.of(ticket));

        // --- invoice creation ---
        InvoiceDTO invoiceDTO = new InvoiceDTO(
            123L,          // invoiceId
            null,          // invoiceNumber
            null,          // orderId
            Instant.now(), // createdAt (not relevant for this test)
            0.0,           // totalAmount
            0.0,           // vatAmount
            null,          // customerInfo
            null,          // sellerInfo
            List.of()      // items
        );

        when(invoiceService.createInvoice(anyLong(), anyString(), anyList(), anyList(), anyInt()))
            .thenReturn(invoiceDTO);

        when(invoiceService.getInvoicePdf(123L))
            .thenReturn(new byte[]{1, 2, 3});

        // --- performance & ticket PDFs ---
        Performance performance = mock(Performance.class);
        when(performanceRepository.findByPerformanceId(100L))
            .thenReturn(performance);

        when(ticketPdfService.generate(eq(performance), anyList()))
            .thenReturn(new byte[]{4, 5});

        when(pdfMergeService.merge(anyList()))
            .thenReturn(new byte[]{9});

        doNothing().when(purchaseEmailService)
            .sendPurchaseEmail(anyString(), any(byte[].class), any(byte[].class));

        // --- when ---
        checkoutService.pay(5L, 1L, "test@mail.com", null, true);

        // --- then ---
        verify(checkoutSession).setStatus(CheckoutStatus.PAID);
        verify(checkoutSessionRepository).save(checkoutSession);
        verify(cartService).deleteAllTickets(1L);

        verify(purchaseEmailService).sendPurchaseEmail(
            eq("test@mail.com"),
            any(byte[].class),
            any(byte[].class)
        );
    }

    @Test
    void getStatus_returnsDto_forOwner() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);

        when(checkoutSessionRepository.findById(10L)).thenReturn(Optional.of(cs));

        CheckoutDto dto = mock(CheckoutDto.class);
        when(checkoutMapper.toDto(cs, 0)).thenReturn(dto);

        CheckoutDto result = checkoutService.getStatus(10L, 1L);

        assertSame(dto, result);
        verify(checkoutMapper).toDto(cs, 0);
    }

    @Test
    void expireExpiredCheckouts_marksExpired() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);
        when(cs.getCheckoutType()).thenReturn(CheckoutType.CARTCHECKOUT);

        when(checkoutSessionRepository.findAllOpenExpired(any(LocalDateTime.class)))
            .thenReturn(List.of(cs));
        when(cartService.getCartItemsByUserId(1L)).thenReturn(List.of());

        checkoutService.expireExpiredCheckouts();

        verify(cs).setStatus(CheckoutStatus.EXPIRED);
        verify(checkoutSessionRepository).save(cs);
        verify(cartService).getCartItemsByUserId(1L);
    }
}
