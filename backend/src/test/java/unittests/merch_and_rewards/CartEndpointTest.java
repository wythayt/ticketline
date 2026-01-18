package unittests.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import ticketline.api.CartEndpoint;
import ticketline.application.CartService;
import ticketline.application.MerchService;
import ticketline.application.ReservationService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CartEndpointTest {

    @Mock CartService cartService;
    @Mock UserRepository userRepository;
    @Mock ReservationService reservationService;
    @Mock MerchService merchService;

    @Mock Authentication authentication;

    CartEndpoint endpoint;

    @BeforeEach
    void setup() {
        endpoint = new CartEndpoint(cartService, userRepository, reservationService, merchService);
    }

    @Test
    void getRewardPointsTotal_returns0_whenNoAuthentication() {
        int points = endpoint.getRewordPointsTotal(null);
        assertThat(points).isZero();
        verifyNoInteractions(cartService, userRepository);
    }

    @Test
    void getRewardPointsTotal_returns0_whenUserNotFound() {
        when(authentication.getName()).thenReturn("a@b.com");
        when(userRepository.findByEmail("a@b.com")).thenReturn(null);

        int points = endpoint.getRewordPointsTotal(authentication);

        assertThat(points).isZero();
        verify(userRepository).findByEmail("a@b.com");
        verifyNoInteractions(cartService);
    }

    @Test
    void getRewardPointsTotal_delegatesToCartService_whenUserResolved() {
        when(authentication.getName()).thenReturn("a@b.com");
        User u = mock(User.class);
        when(u.getId()).thenReturn(42L);
        when(userRepository.findByEmail("a@b.com")).thenReturn(u);

        when(cartService.getTotalRewardPoints(42L)).thenReturn(123);

        int points = endpoint.getRewordPointsTotal(authentication);

        assertThat(points).isEqualTo(123);
        verify(cartService).getTotalRewardPoints(42L);
    }

    @Test
    void addMerchToCart_doesNothing_whenUserNotAuthenticated() {
        endpoint.addMerchToCart(null, 10L, 2);
        verifyNoInteractions(cartService, userRepository);
    }

    @Test
    void addMerchToCart_callsService_whenUserResolved() {
        when(authentication.getName()).thenReturn("x@y.com");
        User u = mock(User.class);
        when(u.getId()).thenReturn(7L);
        when(userRepository.findByEmail("x@y.com")).thenReturn(u);

        endpoint.addMerchToCart(authentication, 99L, 3);

        verify(cartService).addMerchToCart(7L, 99L, 3);
    }

    @Test
    void changeMerchQuantity_throws_whenMerchNotInCart() {
        when(authentication.getName()).thenReturn("x@y.com");
        User u = mock(User.class);
        when(u.getId()).thenReturn(7L);
        when(userRepository.findByEmail("x@y.com")).thenReturn(u);

        when(cartService.getMerchCartItem(7L, 55L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> endpoint.changeMerchQuantity(authentication, 55L, 1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Merch item not found in cart");

        verify(cartService).getMerchCartItem(7L, 55L);
        verify(cartService, never()).changeMerchCartItemQuantity(anyLong(), anyLong(), anyInt());
        verify(cartService, never()).deleteTicket(anyLong(), anyLong());
    }

    @Test
    void changeMerchQuantity_deletesCartItem_whenQuantityIsZeroOrLess() {
        when(authentication.getName()).thenReturn("x@y.com");
        User u = mock(User.class);
        when(u.getId()).thenReturn(7L);
        when(userRepository.findByEmail("x@y.com")).thenReturn(u);

        CartItem cartItem = mock(CartItem.class);
        when(cartItem.getCartItemId()).thenReturn(777L);
        when(cartService.getMerchCartItem(7L, 55L)).thenReturn(Optional.of(cartItem));

        endpoint.changeMerchQuantity(authentication, 55L, 0);

        verify(cartService).deleteTicket(7L, 777L);
        verify(cartService, never()).changeMerchCartItemQuantity(anyLong(), anyLong(), anyInt());
    }

    @Test
    void changeMerchQuantity_callsChangeQuantity_whenPositiveQuantity() {
        when(authentication.getName()).thenReturn("x@y.com");
        User u = mock(User.class);
        when(u.getId()).thenReturn(7L);
        when(userRepository.findByEmail("x@y.com")).thenReturn(u);

        when(cartService.getMerchCartItem(7L, 55L)).thenReturn(Optional.of(mock(CartItem.class)));

        endpoint.changeMerchQuantity(authentication, 55L, 4);

        verify(cartService).changeMerchCartItemQuantity(7L, 55L, 4);
        verify(cartService, never()).deleteTicket(anyLong(), anyLong());
    }
}

