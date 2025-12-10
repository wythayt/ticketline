package ticketline.application.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.api.dto.CartItemDto;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.application.CartService;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.api.mapper.CartMapper;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PerformanceRepository performanceRepository;
    private final CartMapper cartMapper;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, PerformanceRepository performanceRepository,
                           CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.performanceRepository = performanceRepository;
        this.cartMapper = cartMapper;
    }

    @Override
    public Stream<CartItemInfoDto> getCartByUserId(long userId){
        LOG.debug("getCartByUserId called with userId={}", userId);
        //todo get user by userId when user repository is available
        User user = new User();
        Cart cart = cartRepository.findCartByUser(user);

        if (cart == null) {
            LOG.info("No cart found for userId={}", userId);
            throw new NotFoundException("No cart for user");
        }

        List<CartItem> cartItems = cart.getCartItems();

        for (CartItem item : cartItems) {
            if(!checkThatCartItemIsAvailable(item)){
                item.unavailable(true);
            }
        }

        return cart.getCartItems()
            .stream()
            .map(cartMapper::cartToCartInfoDto);
    }

    @Override
    public void addTicketToCart(long userId, long performanceId, int quantity){
        LOG.debug("addTicketToCart called with userId={}, performanceId={}, quantity={}", userId, performanceId, quantity);
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        //todo get user by userId when user repository is available
        User user = new User();

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            LOG.info("No cart found for userId={}, creating new cart", userId);
            cart = new Cart(user);
        }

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
        //todo get user by userId when user repository is available
        User user = new User();
        Performance performance = performanceRepository.findByPerformanceId(performanceId);

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            LOG.warn("No cart for userId={}", userId);
            throw new NotFoundException("No cart for user");
        }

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
    public void deleteTicket(long userId, long performanceId) {
        LOG.debug("deleteTicket called with userId={}, performanceId={}", userId, performanceId);
        //todo get user by userId when user repository is available
        User user = new User();

        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            LOG.warn("Performance not found for performanceId={}", performanceId);
            throw new NotFoundException("No such performance");
        }

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            LOG.warn("No cart for userId={}", userId);
            throw new NotFoundException("No cart for user");
        }

        CartItem currentItem = cartItemRepository.findByCartAndPerformance(cart, performance);
        if (currentItem == null) {
            LOG.warn("No such ticket in cart for userId={} and performanceId={}", userId, performanceId);
            throw new NotFoundException("No such ticket in cart");
        }
    }

    @Override
    public void deleteAllTickets(long userId) {
        LOG.debug("deleteAllTickets called with userId={}", userId);
        //todo get user by userId when user repository is available
        User user = new User();

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            LOG.warn("No cart for userId={}", userId);
            throw new NotFoundException("No cart for user");
        }

        cartRepository.delete(cart);
        LOG.info("Deleted cart and all tickets for userId={}", userId);
    }

    @Override
    public void checkout(long userId) {
        deleteAllTickets(userId);
        //todo connect with payment service
    }

    @Override
    public double getTotal(long userId) {
        double total = 0.0;

        List<CartItemInfoDto> cartItems = getCartByUserId(userId).toList();
        for( CartItemInfoDto item : cartItems) {
            total = total + item.performanceDto().price() + item.quantity();
        }

        return total;
    }

    @Override
    public boolean checkThatCartItemIsAvailable(CartItem cartItem) {
        return false;
    }
}
