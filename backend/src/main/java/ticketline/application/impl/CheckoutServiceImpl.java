package ticketline.application.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.application.SeatMapService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutSessionRepository checkoutSessionRepository;
    private final CartService cartService;
    private final CheckoutMapper checkoutMapper;
    private final SeatMapService seatMapService;
    private final UserRepository userRepository;

    public CheckoutServiceImpl(
        CheckoutSessionRepository checkoutSessionRepository,
        CartService cartService,
        CheckoutMapper checkoutMapper,
        SeatMapService seatMapService,
        UserRepository userRepository
    ) {
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.cartService = cartService;
        this.checkoutMapper = checkoutMapper;
        this.seatMapService = seatMapService;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public long startCheckout(long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new NotFoundException("User not found");
        }

        CheckoutSession checkoutSession = new CheckoutSession(
            user,
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(10),
            CheckoutStatus.OPEN,
            cartService.getTotal(userId)
        );

        CheckoutSession saved = checkoutSessionRepository.save(checkoutSession);
        buyTickets(userId);

        return saved.getId();
    }


    @Override
    public CheckoutDto getStatus(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        return checkoutMapper.toDto(checkoutSession);
    }

    @Override
    public void pay(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        if (checkoutSession.getStatus() != CheckoutStatus.OPEN) {
            throw new IllegalStateException("Checkout is not open");
        }

        checkoutSession.setStatus(CheckoutStatus.PAID);
        checkoutSessionRepository.save(checkoutSession);

        cartService.deleteAllTickets(userId);


        //todo generate tickets and send email
    }

    @Override
    @Transactional
    public void cancel(long checkoutId, Long userId) {
        userCheck(checkoutId, userId);

        CheckoutSession checkoutSession =
            checkoutSessionRepository.findById(checkoutId)
                .orElseThrow(() ->
                    new NotFoundException("Checkout not found with id: " + checkoutId)
                );

        if (checkoutSession.getStatus() != CheckoutStatus.OPEN) {
            throw new IllegalStateException("Checkout is not open");
        }

        checkoutSession.setStatus(CheckoutStatus.CANCELLED);
        checkoutSessionRepository.save(checkoutSession);

        releaseTickets(userId);
    }

    @Override
    @Transactional
    public void expireExpiredCheckouts() {
        LocalDateTime now = LocalDateTime.now();
        List<CheckoutSession> expiredCheckouts = checkoutSessionRepository.findAllOpenExpired(now);


        for (CheckoutSession checkoutSession : expiredCheckouts) {
            checkoutSession.setStatus(CheckoutStatus.EXPIRED);
            checkoutSessionRepository.save(checkoutSession);
            releaseTickets(checkoutSession.getUser().getId());
        }
    }

    private void userCheck(long checkoutId, Long userId) {
        CheckoutSession checkoutSession = checkoutSessionRepository.findById(checkoutId)
            .orElseThrow(() -> new IllegalArgumentException("Checkout session not found"));

        if (!checkoutSession.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User does not own this checkout session");
        }
    }

    private void releaseTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if(cartItem.isUnavailable()){
                continue;
            }
            VenueType type = cartItem.getPerformance().getVenueLayout().getType();

            switch (type) {
                case STANDING:
                    seatMapService.releaseStanding(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getQuantity());
                    break;

                case SEATED:
                    for (Long seatId : cartItem.getSeatIds()) {
                        seatMapService.releaseSeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                    }
                    break;

                case SECTOR:
                    seatMapService.releaseSector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                    break;
            }

        }
    }

    private void buyTickets(long userId) {
        List<CartItem> cartItems = cartService.getCartItemsByUserId(userId);
        for (CartItem cartItem : cartItems) {
            if(cartItem.isUnavailable()){
                continue;
            }
            VenueType type = cartItem.getPerformance().getVenueLayout().getType();

            switch (type) {
                case STANDING:
                    seatMapService.buyStanding(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getQuantity());
                    break;

                case SEATED:
                    for (Long seatId : cartItem.getSeatIds()) {
                        seatMapService.buySeat(userId, cartItem.getPerformance().getPerformanceId(), seatId);
                    }
                    break;

                case SECTOR:
                    seatMapService.buySector(userId, cartItem.getPerformance().getPerformanceId(), cartItem.getSectorId(), cartItem.getQuantity());
                    break;
            }

        }
    }

}
