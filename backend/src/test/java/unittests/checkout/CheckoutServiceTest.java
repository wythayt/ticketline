package unittests.checkout;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.application.CartService;
import ticketline.application.impl.CheckoutServiceImpl;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.infrastructure.Types.CheckoutStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CheckoutSessionRepository checkoutSessionRepository;

    @Mock
    private CartService cartService;

    @Mock
    private CheckoutMapper checkoutMapper;

    @InjectMocks
    private CheckoutServiceImpl checkoutService;

    // --------------------------------------------------
    // startCheckout
    // --------------------------------------------------

    @Test
    void startCheckout_createsCheckout_andPersistsIt() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        when(cartService.getTotal(1L)).thenReturn(25.0);
        when(cartService.getCartItemsByUserId(1L)).thenReturn(List.of());

        when(checkoutSessionRepository.save(any(CheckoutSession.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        checkoutService.startCheckout(user);

        verify(checkoutSessionRepository).save(any(CheckoutSession.class));
        verify(cartService).getTotal(1L);
        verify(cartService).getCartItemsByUserId(1L);
    }

    // --------------------------------------------------
    // getStatus
    // --------------------------------------------------

    @Test
    void getStatus_returnsDto_forOwner() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);

        when(checkoutSessionRepository.findById(10L))
            .thenReturn(Optional.of(cs));

        CheckoutDto dto = mock(CheckoutDto.class);
        when(checkoutMapper.toDto(cs)).thenReturn(dto);

        CheckoutDto result = checkoutService.getStatus(10L, 1L);

        assertSame(dto, result);
        verify(checkoutMapper).toDto(cs);
    }

    @Test
    void getStatus_throwsIfUserIsNotOwner() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(owner);

        when(checkoutSessionRepository.findById(10L))
            .thenReturn(Optional.of(cs));

        assertThrows(IllegalArgumentException.class, () ->
            checkoutService.getStatus(10L, 2L)
        );
    }

    // --------------------------------------------------
    // pay
    // --------------------------------------------------

    @Test
    void pay_openCheckout_marksPaid_andClearsCart() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);
        when(cs.getStatus()).thenReturn(CheckoutStatus.OPEN);

        when(checkoutSessionRepository.findById(5L))
            .thenReturn(Optional.of(cs));

        checkoutService.pay(5L, 1L);

        verify(cs).setStatus(CheckoutStatus.PAID);
        verify(checkoutSessionRepository).save(cs);
        verify(cartService).deleteAllTickets(1L);
    }

    @Test
    void pay_throwsIfCheckoutNotOpen() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);
        when(cs.getStatus()).thenReturn(CheckoutStatus.CANCELLED);

        when(checkoutSessionRepository.findById(5L))
            .thenReturn(Optional.of(cs));

        assertThrows(IllegalStateException.class, () ->
            checkoutService.pay(5L, 1L)
        );
    }

    // --------------------------------------------------
    // cancel
    // --------------------------------------------------

    @Test
    void cancel_openCheckout_marksCancelled_andReleasesTickets() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        CheckoutSession cs = mock(CheckoutSession.class);
        when(cs.getUser()).thenReturn(user);
        when(cs.getStatus()).thenReturn(CheckoutStatus.OPEN);

        when(checkoutSessionRepository.findById(7L))
            .thenReturn(Optional.of(cs));

        when(cartService.getCartItemsByUserId(1L)).thenReturn(List.of());

        checkoutService.cancel(7L, 1L);

        verify(cs).setStatus(CheckoutStatus.CANCELLED);
        verify(checkoutSessionRepository).save(cs);
        verify(cartService).getCartItemsByUserId(1L);
    }

    // --------------------------------------------------
    // expireExpiredCheckouts (worker logic)
    // --------------------------------------------------

    @Test
    void expireExpiredCheckouts_marksExpired() {
        CheckoutSession cs = mock(CheckoutSession.class);

        when(checkoutSessionRepository.findAllOpenExpired(any(LocalDateTime.class)))
            .thenReturn(List.of(cs));

        checkoutService.expireExpiredCheckouts();

        verify(cs).setStatus(CheckoutStatus.EXPIRED);
        verify(checkoutSessionRepository).save(cs);
    }
}