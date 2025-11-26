package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.CartItemInfoDto;
import ticketline.application.CartService;
import ticketline.domain.model.Cart;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.CartRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.exception.NotFoundException;
import ticketline.infrastructure.mapper.CartMapper;

import java.util.stream.Stream;

//todo add logging

@Service
public class CartServiceImpl implements CartService {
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
    public Stream<CartItemInfoDto> getCartByUserId(long userId) throws IllegalArgumentException {
        //todo get user by userId when user repository is available
        User user = new User();
        Cart cart = cartRepository.findCartByUser(user);

        return cart.getCartItems()
            .stream()
            .map(cartMapper::cartToCartInfoDto);
    }

    @Override
    public void addTicketToCart(long userId, long performanceId, int quantity) throws IllegalArgumentException {
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        //todo get user by userId when user repository is available
        User user = new User();

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            cart = new Cart(user);
        }

        try {
            changeTicketQuantity(userId, performanceId, quantity);
        } catch (NotFoundException e) {
            CartItem cartItem = new CartItem(cart, performance, quantity);
        }
    }

    @Override
    public void changeTicketQuantity(long userId, long performanceId, int quantity) throws NotFoundException {
        //todo get user by userId when user repository is available
        User user = new User();
        Performance performance = performanceRepository.findByPerformanceId(performanceId);

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            throw new NotFoundException("No cart for user");
        }

        CartItem currentItem = cartItemRepository.findByCartAndPerformance(cart, performance);
        if (currentItem == null) {
            throw new NotFoundException("No such ticket in cart");
        }

        currentItem.setQuantity(currentItem.getQuantity() + quantity);
        cartItemRepository.save(currentItem);
    }


    @Override
    public void deleteTicket(long userId, long performanceId) throws NotFoundException {
        //todo get user by userId when user repository is available
        User user = new User();

        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            throw new NotFoundException("No such performance");
        }

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            throw new NotFoundException("No cart for user");
        }

        CartItem currentItem = cartItemRepository.findByCartAndPerformance(cart, performance);
        if (currentItem == null) {
            throw new NotFoundException("No such ticket in cart");
        }
    }

    @Override
    public void deleteAllTickets(long userId) throws IllegalArgumentException {
        //todo get user by userId when user repository is available
        User user = new User();

        Cart cart = cartRepository.findCartByUser(user);
        if (cart == null) {
            throw new NotFoundException("No cart for user");
        }

        cartRepository.delete(cart);
    }
}
