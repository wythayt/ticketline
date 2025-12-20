package unittests.cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.api.mapper.CartMapper;
import ticketline.application.impl.CartServiceImpl;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//todo fix this test class
@Disabled
public class CartServiceTest {

    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private PerformanceRepository performanceRepository;
    private CartMapper cartMapper;
    private CartServiceImpl service;
    private UserRepository userRepository;
    private SeatmapSectorJpaRepository performanceSectorRepository;
    private SeatmapSeatJpaRepository performanceSeatRepository;


    /**
     * Initializes fresh Mockito mocks and a new CartServiceImpl
     * instance before each test method.
     */
    @BeforeEach
    void setUp() {
        cartRepository = mock(CartRepository.class);
        cartItemRepository = mock(CartItemRepository.class);
        performanceRepository = mock(PerformanceRepository.class);
        cartMapper = mock(CartMapper.class);
        userRepository = mock(UserRepository.class);
        performanceSectorRepository = mock(SeatmapSectorJpaRepository.class);
        performanceSeatRepository = mock(SeatmapSeatJpaRepository.class);

        service = new CartServiceImpl(cartRepository, cartItemRepository, performanceRepository, cartMapper, userRepository, performanceSectorRepository, performanceSeatRepository);
    }

    /**
     * Verifies that addStandingToCart creates and saves a new CartItem when
     * no existing item for the given performance is present in the user's
     * cart.
     */
    @Test
    void addStandingToCart_whenItemMissing_createsNewCartItem() {
        long userId = 10L;
        long perfId = 100L;
        int quantity = 2;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        // ensure getUser() returns the same spy user
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);
        Performance performance = new Performance();
        performance.setDate(LocalDate.now());
        performance.setTime(LocalTime.of(20,0));
        //performance.setAvailableTickets(5);

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(null);

        service.addStandingToCart(userId, perfId, quantity);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository, times(1)).save(captor.capture());
        CartItem saved = captor.getValue();
        assertEquals(quantity, saved.getQuantity());
        assertEquals(performance, saved.getPerformance());
        assertEquals(cart, saved.getCart());
    }

    /**
     * Verifies that changeTicketQuantity throws NotFoundException when
     * the user has no cart.
     */
    @Test
    void changeTicketQuantity_noCart_throwsNotFound() {
        long userId = 10L;
        long perfId = 100L;

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.changeTicketQuantity(userId, perfId, 1));
    }

    /**
     * Verifies that changeTicketQuantity increases the quantity of an
     * existing CartItem by the specified delta and saves the updated
     * cart item.
     */
    @Test
    void changeTicketQuantity_existingItem_updatesQuantityAndSaves() {
        long userId = 10L;
        long perfId = 100L;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        // ensure getUser() returns the same spy user
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);

        Performance performance = new Performance();
        performance.setDate(LocalDate.now());
        performance.setTime(LocalTime.of(20,0));
        //performance.setAvailableTickets(10);

        CartItem existing = new CartItem(cart, performance, 1);

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(existing);

        service.changeTicketQuantity(userId, perfId, 3);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository, times(1)).save(captor.capture());
        CartItem saved = captor.getValue();
        assertEquals(4, saved.getQuantity()); // 1 + 3
    }

    /**
     * Verifies that changeTicketQuantity throws IllegalArgumentException
     * when the requested increase would exceed the available tickets for
     * the performance and that the cart item is not saved.
     */
    @Test
    void changeTicketQuantity_exceedsAvailability_throwsIllegalArgument() {
        long userId = 10L;
        long perfId = 100L;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        // ensure getUser() returns the same spy user
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);

        Performance performance = new Performance();
        performance.setDate(LocalDate.now());
        performance.setTime(LocalTime.of(20,0));
        //performance.setAvailableTickets(3);

        CartItem existing = new CartItem(cart, performance, 2);

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(existing);

        assertThrows(IllegalArgumentException.class, () -> service.changeTicketQuantity(userId, perfId, 2));
        verify(cartItemRepository, never()).save(any());
    }

    /**
     * Verifies that getTotal calculates the sum of price multiplied by
     * quantity for all items in the user's cart.
     */
    @Test
    void getTotalValue_returnsSumOfAllItems() {
        long userId = 10L;
        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        // ensure getUser() returns the same spy user
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);

        Performance perf1 = new Performance();
        //perf1.setPrice(10.0);
        CartItem item1 = new CartItem(cart, perf1, 2); // total 20

        Performance perf2 = new Performance();
        //perf2.setPrice(5.5);
        CartItem item2 = new CartItem(cart, perf2, 3); // total 16.5

        cart.getCartItems().add(item1);
        cart.getCartItems().add(item2);

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);

        double total = service.getTotal(userId);
        assertEquals(36.5, total, 0.0001);
    }
}
