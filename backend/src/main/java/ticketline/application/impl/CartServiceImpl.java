package ticketline.application.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.CartItemDto;
import ticketline.api.mapper.CartMapper;
import ticketline.application.CartService;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.repository.VenueSectorRepository;
import ticketline.infrastructure.Types.PriceType;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CartServiceImpl implements CartService {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PerformanceRepository performanceRepository;
    private final CartMapper cartMapper;
    private final UserRepository userRepository;
    private final SeatmapSectorJpaRepository performanceSectorRepository;
    private final SeatmapSeatJpaRepository performanceSeatRepository;
    private final VenueSectorRepository venueSectorRepository;
    private final CheckoutSessionRepository checkoutSessionRepository;
    private final MerchRepository merchRepository;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, PerformanceRepository performanceRepository,
                           CartMapper cartMapper, UserRepository userRepository, SeatmapSectorJpaRepository performanceSectorRepository,
                           SeatmapSeatJpaRepository performanceSeatRepository, VenueSectorRepository venueSectorRepository,
                           CheckoutSessionRepository checkoutSessionRepository, MerchRepository merchRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.performanceRepository = performanceRepository;
        this.cartMapper = cartMapper;
        this.userRepository = userRepository;
        this.performanceSectorRepository = performanceSectorRepository;
        this.performanceSeatRepository = performanceSeatRepository;
        this.venueSectorRepository = venueSectorRepository;
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.merchRepository = merchRepository;
    }

    @Transactional
    @Override
    public List<CartItemDto> getCartByUserId(long userId) {
        LOG.debug("getCartByUserId called with userId={}", userId);
        if (checkoutSessionRepository.existsOpenCartCheckoutByUserId(userId)) {
            return List.of();
        }
        Cart cart = getCart(userId);

        List<CartItem> cartItems = cart.getCartItems();

        for (CartItem item : cartItems) {
            item.unavailable(!checkThatCartItemIsAvailable(item));
        }

        return cart.getCartItems()
            .stream()
            .map(cartMapper::cartToCartInfoDto).toList();
    }

    @Override
    public List<CartItem> getCartItemsByUserId(Long userId) {
        LOG.debug("getCartItemsByUserId called with userId={}", userId);
        Cart cart = getCart(userId);

        return cart.getCartItems();
    }

    @Override
    public void addSeatsToCart(Long userId, long performanceId, List<Long> seatIds) {
        LOG.debug("addSeatsToCart called with userId={}, performanceId={}, seatIds={}", userId, performanceId, seatIds);
        Performance performance = getPerformance(performanceId);
        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        try {
            changeTicketQuantity(userId, performanceId, seatIds.size());
            CartItem cartItem = cartItemRepository.findByCartAndPerformance(cart, performance);
            cartItem.setSeatIds(seatIds);
            cartItemRepository.save(cartItem);

        } catch (NotFoundException e) {
            LOG.debug("Cart item not found while changing quantity, creating new cart item: userId={}, performanceId={}", userId, performanceId);
            CartItem cartItem = new CartItem(cart, performance, seatIds.size());
            cartItem.setSeatIds(seatIds);
            cartItemRepository.save(cartItem);

            LOG.info("Created new cart item for userId={}, performanceId={}, quantity={}", userId, performanceId, seatIds.size());
        }
    }

    @Override
    @Transactional
    public void addSectorToCart(Long userId, long performanceId, long sectorId, int quantity) {
        LOG.debug("addSectorToCart called with userId={}, performanceId={}, sectorId={}, quantity={}", userId, performanceId, sectorId, quantity);
        Performance performance = getPerformance(performanceId);
        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        try {
            changeTicketQuantity(userId, performanceId, quantity);
            CartItem cartItem = cartItemRepository.findByCartAndPerformance(cart, performance);
            cartItem.setSectorId(sectorId);
            updateSectorCategory(cartItem, sectorId, quantity);
            cartItemRepository.save(cartItem);
        } catch (NotFoundException e) {
            LOG.debug("Cart item not found while changing quantity, creating new cart item: userId={}, performanceId={}", userId, performanceId);
            CartItem cartItem = new CartItem(cart, performance, quantity);
            cartItem.setSectorId(sectorId);
            updateSectorCategory(cartItem, sectorId, quantity);
            cartItemRepository.save(cartItem);
            LOG.info("Created new cart item for userId={}, performanceId={}, sectorId={}, quantity={}", userId, performanceId, sectorId, quantity);
        }
    }

    @Override
    public void addMerchToCart(Long userId, long merchId, int quantity) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);

        CartItem currentItem = cartItemRepository.findByCartAndMerchMerchId(cart, merchId);
        if (currentItem != null) {
            currentItem.setQuantity(currentItem.getQuantity() + quantity);
            cartItemRepository.save(currentItem);
            LOG.debug("Updated merch cart item quantity (userId={}, merchId={}) newQuantity={}", userId, merchId, currentItem.getQuantity());
        } else {
            Merch merch = merchRepository.findMerchByMerchId(merchId);
            CartItem cartItem = new CartItem(cart, merch, quantity);
            cartItemRepository.save(cartItem);
            LOG.info("Created new merch cart item for userId={}, merchId={}, quantity={}", userId, merchId, quantity);
        }
    }

    @Override
    @Transactional
    public int getTotalRewardPoints(long userId) {
        int total = 0;
        List<CartItem> cartItems = getCart(userId).getCartItems();
        for (CartItem item : cartItems) {
            if (item.getMerch() != null) {
                if(item.getMerch().getPriceType() == PriceType.POINTS) {
                    total += (int) item.getMerch().getPrice() * item.getQuantity();
                }
            }
        }
        return total;
    }


    @Override
    public void addStandingToCart(long userId, long performanceId, int quantity) {
        LOG.debug("addStandingToCart called with userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        Performance performance = getPerformance(performanceId);
        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        try {
            changeTicketQuantity(userId, performanceId, quantity);
        } catch (NotFoundException e) {
            LOG.debug("Cart item not found while changing quantity, creating new cart item: userId={}, performanceId={}", userId, performanceId);
            CartItem cartItem = new CartItem(cart, performance, quantity);
            cartItemRepository.save(cartItem);
            LOG.info("Created new cart item for userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        }
    }

    @Override
    public void changeTicketQuantity(long userId, long performanceId, int quantity) {
        LOG.debug("changeTicketQuantity called with userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        if (quantity <= 0) {
            LOG.warn("Invalid quantity change requested: userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        Performance performance = getPerformance(performanceId);
        Cart cart = getCart(userId);

        CartItem currentItem = cartItemRepository.findByCartAndPerformance(cart, performance);
        if (currentItem == null) {
            LOG.warn("No such ticket in cart for userId={} and performanceId={}", userId, performanceId);
            throw new NotFoundException("No such ticket in cart");
        }

        currentItem.setQuantity(currentItem.getQuantity() + quantity);
        cartItemRepository.save(currentItem);
        LOG.debug("Updated cart item quantity (userId={}, performanceId={}) newQuantity={}", userId, performanceId, currentItem.getQuantity());
    }


    @Override
    public void deleteTicket(long userId, long cartItemId) {
        LOG.debug("deleteTicket called with userId={}, cartItemId={}", userId, cartItemId);
        CartItem currentItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> {
                LOG.warn("No such cart item for userId={} and cartItemId={}", userId, cartItemId);
                return new NotFoundException("No such cart item in cart");
            });

        Cart cart = currentItem.getCart();
        if (cart == null || cart.getUser() == null || !cart.getUser().getId().equals(userId)) {
            LOG.warn("Cart item does not belong to userId={} (cartItemId={})", userId, cartItemId);
            throw new NotFoundException("No such cart item in cart");
        }

        cartItemRepository.delete(currentItem);
        LOG.info("Deleted cart item for userId={}, cartItemId={}", userId, cartItemId);

    }

    @Override
    @Transactional
    public void deleteAllTickets(long userId) {
        LOG.debug("deleteAllTickets called with userId={}", userId);

        Cart cart = getCart(userId);

        List<CartItem> cartItems = new ArrayList<>(cart.getCartItems());
        List<CartItem> itemsToDelete = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.getMerch() != null) {
                LOG.debug("Skipping merch item during cart clearance: userId={}, cartItemId={}", userId, cartItem.getCartItemId());
                continue;
            }
            itemsToDelete.add(cartItem);
        }

        if (!itemsToDelete.isEmpty()) {
            cartItemRepository.deleteAll(itemsToDelete);
            cart.getCartItems().removeAll(itemsToDelete);
        }
        LOG.info("Cleared all merch items for userId={}", userId);
    }


    @Transactional
    @Override
    public double getTotal(long userId) {
        if (checkoutSessionRepository.existsOpenCartCheckoutByUserId(userId)) {
            return 0.0;
        }

        double subtotal = calculateSubtotal(userId);
        Cart cart = getCart(userId);
        int appliedPoints = normalizeRewardPointsDiscount(userId, cart, subtotal);

        double total = subtotal - appliedPoints;
        return Math.max(0.0, total);
    }

    @Override
    @Transactional
    public int getRewardPointsDiscount(long userId) {
        Cart cart = getCart(userId);
        double subtotal = calculateSubtotal(userId);
        return normalizeRewardPointsDiscount(userId, cart, subtotal);
    }

    @Override
    @Transactional
    public void setRewardPointsDiscount(long userId, int points) {
        if (checkoutSessionRepository.existsOpenCartCheckoutByUserId(userId)) {
            LOG.warn("Cannot update points discount during open checkout: userId={}", userId);
            throw new IllegalStateException("Checkout is already in progress");
        }
        if (points < 0) {
            LOG.warn("Negative points discount requested: userId={}, points={}", userId, points);
            throw new IllegalArgumentException("Points discount must be non-negative");
        }

        Cart cart = getCart(userId);
        double subtotal = calculateSubtotal(userId);
        int maxAllowed = calculateMaxDiscountPoints(userId, subtotal);

        if (points > maxAllowed) {
            LOG.warn("Requested points discount exceeds limit: userId={}, requested={}, maxAllowed={}, subtotal={}",
                userId, points, maxAllowed, subtotal);
            throw new IllegalArgumentException("Points discount exceeds available balance or cart total");
        }

        cart.setRewardPointsDiscount(points);
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void clearRewardPointsDiscount(long userId) {
        Cart cart = getCart(userId);
        if (cart.getRewardPointsDiscount() != 0) {
            cart.setRewardPointsDiscount(0);
            cartRepository.save(cart);
        }
    }


    //for ticket reservation limit
    @Override
    public int getTotalQuantity(long userId) {
        if (checkoutSessionRepository.existsOpenCartCheckoutByUserId(userId)) {
            return 0;
        }
        List<CartItem> cartItems = getCart(userId).getCartItems();
        int totalQuantity = 0;
        for (CartItem item : cartItems) {
            totalQuantity += item.getQuantity();
        }
        return totalQuantity;
    }

    @Override
    public boolean checkThatCartItemIsAvailable(CartItem cartItem) {

        if (cartItem.getMerch() != null) {
            if (cartItem.getMerch().getQuantity() < cartItem.getQuantity()) {
                LOG.info("Not enough merch available for merchId={}. Requested={}, Available={}",
                    cartItem.getMerch().getMerchId(),
                    cartItem.getQuantity(),
                    cartItem.getMerch().getQuantity());
                return false;
            }
            return true;
        }

        VenueType type = cartItem.getPerformance().getVenueLayout().getType();
        switch (type) {
            case STANDING:
                int availableTickets = cartItem.getPerformance().getStandingAvailability();
                if (cartItem.getQuantity() > availableTickets) {
                    LOG.info("Not enough standing tickets available for performanceId={}. Requested={}, Available={}",
                        cartItem.getPerformance().getPerformanceId(),
                        cartItem.getQuantity(),
                        availableTickets);
                    return false;
                }
                break;

            case SECTOR:
                Long sectorId = cartItem.getSectorId();
                PerformanceSector performanceSector = performanceSectorRepository.findSector(cartItem.getPerformance().getPerformanceId(), sectorId);
                if (performanceSector == null || cartItem.getQuantity() > performanceSector.getAvailable()) {
                    LOG.info("Not enough sector tickets available for performanceId={}, sectorId={}. Requested={}, Available={}",
                        cartItem.getPerformance().getPerformanceId(),
                        sectorId,
                        cartItem.getQuantity(),
                        performanceSector != null ? performanceSector.getAvailable() : 0);
                    return false;
                }
                break;

            case SEATED:
                List<Long> seatIds = cartItem.getSeatIds();
                for (Long seatId : seatIds) {
                    PerformanceSeat seat = performanceSeatRepository.findSeat(cartItem.getPerformance().getPerformanceId(), seatId);
                    if (seat == null || seat.isBooked()) {
                        LOG.info("Seat not available for performanceId={}, seatId={}",
                            cartItem.getPerformance().getPerformanceId(),
                            seatId);
                        return false;
                    }
                }
                break;
        }
        return true;
    }


    private User getUser(long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            LOG.warn("User not found for userId={}", userId);
            throw new NotFoundException("No such user");
        }
        return user;
    }

    private Performance getPerformance(long performanceId) {
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            LOG.warn("Performance not found for performanceId={}", performanceId);
            throw new NotFoundException("No such performance");
        }
        return performance;
    }

    private Cart getCart(long userId) {
        User user = getUser(userId);
        return getOrCreateCart(user);
    }

    private Cart getOrCreateCart(User user) {
        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            LOG.info("No cart found for userId={}, creating new empty cart", user.getId());
            cart = new Cart(user);
            cart = cartRepository.save(cart);
        }
        return cart;
    }

    private double calculateSubtotal(long userId) {
        double subtotal = 0.0;
        List<CartItem> cartItems = getCart(userId).getCartItems();
        for (CartItem item : cartItems) {

            if (item.isUnavailable()) {
                continue;
            }

            if (item.getMerch() != null) {
                if (item.getMerch().getPriceType() == PriceType.MONEY) {
                    subtotal += item.getMerch().getPrice() * item.getQuantity();
                }
                continue;
            }

            VenueType type = item.getPerformance().getVenueLayout().getType();

            switch (type) {
                case STANDING:
                    subtotal += item.getQuantity() * item.getPerformance().getStandingPrice();
                    break;

                case SECTOR:
                    Long sectorId = item.getSectorId();
                    PerformanceSector performanceSector = performanceSectorRepository.findSector(item.getPerformance().getPerformanceId(), sectorId);
                    subtotal += item.getQuantity() * performanceSector.getPrice();
                    break;

                case SEATED:
                    List<Long> seatIds = item.getSeatIds();

                    for (Long seatId : seatIds) {
                        PerformanceSeat seat = performanceSeatRepository.findSeat(item.getPerformance().getPerformanceId(), seatId);
                        subtotal += seat.getPrice();
                    }
                    break;
            }
        }
        return subtotal;
    }

    private int normalizeRewardPointsDiscount(long userId, Cart cart, double subtotal) {
        int requested = cart.getRewardPointsDiscount();
        int maxAllowed = calculateMaxDiscountPoints(userId, subtotal);
        int applied = Math.min(requested, maxAllowed);
        if (applied != requested) {
            LOG.warn("Adjusted points discount: userId={}, requested={}, applied={}, subtotal={}, maxAllowed={}",
                userId, requested, applied, subtotal, maxAllowed);
            cart.setRewardPointsDiscount(applied);
            cartRepository.save(cart);
        }
        return applied;
    }

    private int calculateMaxDiscountPoints(long userId, double subtotal) {
        User user = getUser(userId);
        int rewardPointsInCart = getTotalRewardPoints(userId);
        int availablePoints = Math.max(0, user.getRewordPoints() - rewardPointsInCart);
        int maxByTotal = (int) Math.floor(Math.max(subtotal/2, 0.0));
        return Math.min(availablePoints, maxByTotal);
    }

    private void updateSectorCategory(CartItem cartItem, long sectorId, int quantity) {
        VenueSector venueSector = venueSectorRepository.findVenueSectorBySectorId(sectorId);
        if (venueSector == null) {
            return;
        }
        Map<String, Integer> categories = cartItem.getCategories();
        if (categories == null) {
            categories = new HashMap<>();
            cartItem.setCategories(categories);
        }
        String name = venueSector.getName();
        if (name == null || name.isBlank()) {
            return;
        }
        categories.merge(name, quantity, Integer::sum);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CartItem> getMerchCartItem(Long userId, long merchId) {
        Cart cart = getCart(userId);
        CartItem item = cartItemRepository.findByCartAndMerchMerchId(cart, merchId);
        return Optional.ofNullable(item);
    }

    @Override
    @Transactional
    public void changeMerchCartItemQuantity(long userId, long merchId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);

        CartItem item = cartItemRepository.findByCartAndMerchMerchId(cart, merchId);
        if (item == null) {
            throw new NotFoundException("No such merch in cart");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Override
    @Transactional
    public void deleteAllMerch(long userId) {
        LOG.debug("Delete all merch called with userId={}", userId);

        Cart cart = getCart(userId);

        List<CartItem> cartItems = new ArrayList<>(cart.getCartItems());
        List<CartItem> itemsToDelete = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (cartItem.getMerch() == null) {
                LOG.debug("Skipping ticket item during cart clearance: userId={}, cartItemId={}", userId, cartItem.getCartItemId());
                continue;
            }
            itemsToDelete.add(cartItem);
        }

        if (!itemsToDelete.isEmpty()) {
            cartItemRepository.deleteAll(itemsToDelete);
            cart.getCartItems().removeAll(itemsToDelete);
        }
        LOG.info("Cleared all merch items for userId={}", userId);
    }

}
