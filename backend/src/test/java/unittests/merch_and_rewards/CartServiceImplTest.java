package unittests.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import ticketline.api.mapper.CartMapper;
import ticketline.application.impl.CartServiceImpl;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.PriceType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    CartRepository cartRepository;
    @Mock
    CartItemRepository cartItemRepository;
    @Mock
    PerformanceRepository performanceRepository;
    @Mock
    CartMapper cartMapper;
    @Mock
    UserRepository userRepository;
    @Mock
    SeatmapSectorJpaRepository performanceSectorRepository;
    @Mock
    SeatmapSeatJpaRepository performanceSeatRepository;
    @Mock
    VenueSectorRepository venueSectorRepository;
    @Mock
    CheckoutSessionRepository checkoutSessionRepository;
    @Mock
    MerchRepository merchRepository;

    CartServiceImpl service;

    @BeforeEach
    void setup() {
        service = new CartServiceImpl(
            cartRepository, cartItemRepository, performanceRepository,
            cartMapper, userRepository, performanceSectorRepository,
            performanceSeatRepository, venueSectorRepository,
            checkoutSessionRepository, merchRepository
        );
    }

    @Test
    void getTotalRewardPoints_sumsOnlyMerchPricedInPoints() {
        long userId = 1L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        CartItem pointsItem = mock(CartItem.class);
        Merch pointsMerch = mock(Merch.class);
        when(pointsMerch.getPriceType()).thenReturn(PriceType.POINTS);
        when(pointsMerch.getPrice()).thenReturn(5.0);
        when(pointsItem.getMerch()).thenReturn(pointsMerch);
        when(pointsItem.getQuantity()).thenReturn(2);

        CartItem moneyItem = mock(CartItem.class);
        Merch moneyMerch = mock(Merch.class);
        when(moneyItem.getMerch()).thenReturn(moneyMerch);

        CartItem ticketItem = mock(CartItem.class);
        when(ticketItem.getMerch()).thenReturn(null);

        when(cart.getCartItems()).thenReturn(List.of(pointsItem, moneyItem, ticketItem));

        int total = service.getTotalRewardPoints(userId);

        assertThat(total).isEqualTo(10);
    }

    @Test
    void getTotalRewardPoints_truncatesMerchPriceToInt_dueToCast() {
        // documents current behavior: (int) 5.9 == 5
        long userId = 1L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        CartItem pointsItem = mock(CartItem.class);
        Merch pointsMerch = mock(Merch.class);
        when(pointsMerch.getPriceType()).thenReturn(PriceType.POINTS);
        when(pointsMerch.getPrice()).thenReturn(5.9);
        when(pointsItem.getMerch()).thenReturn(pointsMerch);
        when(pointsItem.getQuantity()).thenReturn(2);

        when(cart.getCartItems()).thenReturn(List.of(pointsItem));

        int total = service.getTotalRewardPoints(userId);

        assertThat(total).isEqualTo(10); // 5 * 2, not 6 * 2
    }

    @Test
    void changeMerchCartItemQuantity_throwsOnNonPositiveQuantity() {
        assertThatThrownBy(() -> service.changeMerchCartItemQuantity(1L, 2L, 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Quantity must be positive");
    }

    @Test
    void changeMerchCartItemQuantity_throwsNotFound_whenItemMissing() {
        long userId = 1L;
        long merchId = 2L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        when(cartItemRepository.findByCartAndMerchMerchId(cart, merchId)).thenReturn(null);

        assertThatThrownBy(() -> service.changeMerchCartItemQuantity(userId, merchId, 3))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("No such merch in cart");
    }

    @Test
    void changeMerchCartItemQuantity_updatesAndSaves_whenPresent() {
        long userId = 1L;
        long merchId = 2L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        CartItem item = mock(CartItem.class);
        when(cartItemRepository.findByCartAndMerchMerchId(cart, merchId)).thenReturn(item);

        service.changeMerchCartItemQuantity(userId, merchId, 7);

        verify(item).setQuantity(7);
        verify(cartItemRepository).save(item);
    }

    @Test
    void getMerchCartItem_returnsOptionalFromRepositoryLookup() {
        long userId = 1L;
        long merchId = 2L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        CartItem item = mock(CartItem.class);
        when(cartItemRepository.findByCartAndMerchMerchId(cart, merchId)).thenReturn(item);

        Optional<CartItem> res = service.getMerchCartItem(userId, merchId);

        assertThat(res).contains(item);
    }

    @Test
    void addMerchToCart_incrementsQuantity_whenAlreadyInCart() {
        long userId = 1L;
        long merchId = 9L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        CartItem existing = mock(CartItem.class);
        when(existing.getQuantity()).thenReturn(4);
        when(cartItemRepository.findByCartAndMerchMerchId(cart, merchId)).thenReturn(existing);

        service.addMerchToCart(userId, merchId, 3);

        verify(existing).setQuantity(7);
        verify(cartItemRepository).save(existing);
        verifyNoInteractions(merchRepository);
    }

    @Test
    void addMerchToCart_createsNewItem_whenNotInCart() {
        long userId = 1L;
        long merchId = 9L;

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = mock(Cart.class);
        when(cartRepository.findCartByUser(user)).thenReturn(cart);

        when(cartItemRepository.findByCartAndMerchMerchId(cart, merchId)).thenReturn(null);

        Merch merch = mock(Merch.class);
        when(merchRepository.findMerchByMerchId(merchId)).thenReturn(merch);

        service.addMerchToCart(userId, merchId, 3);

        verify(cartItemRepository).save(any(CartItem.class));
        verify(merchRepository).findMerchByMerchId(merchId);
    }
}

