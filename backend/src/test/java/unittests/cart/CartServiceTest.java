package unittests.cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ticketline.api.mapper.CartMapper;
import ticketline.application.impl.CartServiceImpl;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CartServiceTest {

    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private PerformanceRepository performanceRepository;
    private CartMapper cartMapper;
    private CartServiceImpl service;
    private UserRepository userRepository;
    private SeatmapSectorJpaRepository performanceSectorRepository;
    private SeatmapSeatJpaRepository performanceSeatRepository;
    private VenueSectorRepository venueSectorRepository;
    private CheckoutSessionRepository checkoutSessionRepository;
    private MerchRepository merchRepository;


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
        venueSectorRepository = mock(VenueSectorRepository.class);
        checkoutSessionRepository = mock(CheckoutSessionRepository.class);
        merchRepository = mock(MerchRepository.class);


        service = new CartServiceImpl(
            cartRepository,
            cartItemRepository,
            performanceRepository,
            cartMapper,
            userRepository,
            performanceSectorRepository,
            performanceSeatRepository,
            venueSectorRepository,
            checkoutSessionRepository,
            merchRepository

        );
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
     * Verifies that addSeatsToCart creates a new CartItem with seat ids
     * when no existing item is present.
     */
    @Test
    void addSeatsToCart_whenItemMissing_createsNewCartItemWithSeats() {
        long userId = 10L;
        long perfId = 100L;
        List<Long> seatIds = List.of(11L, 12L);

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);
        Performance performance = new Performance();

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(null);

        service.addSeatsToCart(userId, perfId, seatIds);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository, times(1)).save(captor.capture());
        CartItem saved = captor.getValue();
        assertEquals(seatIds.size(), saved.getQuantity());
        assertEquals(seatIds, saved.getSeatIds());
        assertEquals(performance, saved.getPerformance());
        assertEquals(cart, saved.getCart());
    }

    /**
     * Verifies that addSectorToCart creates a new CartItem with sector id
     * when no existing item is present.
     */
    @Test
    void addSectorToCart_whenItemMissing_createsNewCartItemWithSector() {
        long userId = 10L;
        long perfId = 100L;
        long sectorId = 5L;
        int quantity = 3;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);
        Performance performance = new Performance();

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(null);

        service.addSectorToCart(userId, perfId, sectorId, quantity);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository, times(1)).save(captor.capture());
        CartItem saved = captor.getValue();
        assertEquals(quantity, saved.getQuantity());
        assertEquals(sectorId, saved.getSectorId());
        assertEquals(performance, saved.getPerformance());
        assertEquals(cart, saved.getCart());
    }

    /**
     * Verifies that changeTicketQuantity throws NotFoundException when
     * the cart item does not exist.
     */
    @Test
    void changeTicketQuantity_missingItem_throwsNotFound() {
        long userId = 10L;
        long perfId = 100L;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);
        Performance performance = new Performance();

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);
        when(performanceRepository.findByPerformanceId(perfId)).thenReturn(performance);
        when(cartItemRepository.findByCartAndPerformance(cart, performance)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.changeTicketQuantity(userId, perfId, 1));
        verify(cartItemRepository, never()).save(any());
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
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);
        Performance performance = new Performance();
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
     * Verifies that changeTicketQuantity rejects non-positive increments.
     */
    @Test
    void changeTicketQuantity_nonPositive_throwsIllegalArgument() {
        long userId = 10L;
        long perfId = 100L;

        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        assertThrows(IllegalArgumentException.class, () -> service.changeTicketQuantity(userId, perfId, 0));
    }

    /**
     * Verifies that getTotal calculates the sum for standing, sector, and seated items.
     */
    @Test
    void getTotalValue_returnsSumOfAllItems() {
        long userId = 10L;
        User user = spy(new User());
        when(user.getId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(user);

        Cart cart = new Cart(user);

        VenueLayout standingLayout = new VenueLayout();
        standingLayout.setType(VenueType.STANDING);
        Performance standingPerf = new Performance();
        standingPerf.setPerformanceId(100L);
        standingPerf.setVenueLayout(standingLayout);
        standingPerf.setStandingPrice(10.0);
        CartItem standingItem = new CartItem(cart, standingPerf, 2); // total 20

        VenueLayout sectorLayout = new VenueLayout();
        sectorLayout.setType(VenueType.SECTOR);
        Performance sectorPerf = new Performance();
        sectorPerf.setPerformanceId(200L);
        sectorPerf.setVenueLayout(sectorLayout);
        CartItem sectorItem = new CartItem(cart, sectorPerf, 3); // total 22.5
        sectorItem.setSectorId(5L);

        PerformanceSector performanceSector = new PerformanceSector();
        performanceSector.setPrice(7.5);
        when(performanceSectorRepository.findSector(eq(200L), eq(5L))).thenReturn(performanceSector);

        VenueLayout seatedLayout = new VenueLayout();
        seatedLayout.setType(VenueType.SEATED);
        Performance seatedPerf = new Performance();
        seatedPerf.setPerformanceId(300L);
        seatedPerf.setVenueLayout(seatedLayout);
        CartItem seatedItem = new CartItem(cart, seatedPerf, 2);
        seatedItem.setSeatIds(List.of(11L, 12L));

        PerformanceSeat seat1 = new PerformanceSeat();
        seat1.setPrice(8.0);
        PerformanceSeat seat2 = new PerformanceSeat();
        seat2.setPrice(9.0);
        when(performanceSeatRepository.findSeat(eq(300L), eq(11L))).thenReturn(seat1);
        when(performanceSeatRepository.findSeat(eq(300L), eq(12L))).thenReturn(seat2);

        cart.getCartItems().add(standingItem);
        cart.getCartItems().add(sectorItem);
        cart.getCartItems().add(seatedItem);

        when(cartRepository.findCartByUser(any(User.class))).thenReturn(cart);

        double total = service.getTotal(userId);
        assertEquals(59.5, total, 0.0001);
    }
}
