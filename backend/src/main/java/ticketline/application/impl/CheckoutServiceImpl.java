package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.CheckoutDto;
import ticketline.api.mapper.CheckoutMapper;
import ticketline.application.CartService;
import ticketline.application.CheckoutService;
import ticketline.domain.model.CheckoutSession;
import ticketline.domain.model.User;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.exception.unchecked.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutServiceImpl implements CheckoutService {
    private final CheckoutSessionRepository checkoutSessionRepository;
    private final CartService cartService;
    private final CheckoutMapper checkoutMapper;

    public CheckoutServiceImpl(CheckoutSessionRepository checkoutSessionRepository,
                               CartService cartService,
                               CheckoutMapper checkoutMapper) {
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.cartService = cartService;
        this.checkoutMapper = checkoutMapper;
    }

    @Override
    public long startCheckout(User user) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(10);

        CheckoutSession checkoutSession = new CheckoutSession(
            user,
            now,
            expiresAt,
            CheckoutStatus.OPEN,
            cartService.getTotal(user.getId())
            );

        CheckoutSession saved = checkoutSessionRepository.save(checkoutSession);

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

        cartService.deleteAllTickets(userId);
    }

    @Override
    public void expireExpiredCheckouts() {
        LocalDateTime now = LocalDateTime.now();
        List <CheckoutSession> expiredCheckouts = checkoutSessionRepository.findAllOpenExpired(LocalDateTime.now());


        for (CheckoutSession checkoutSession : expiredCheckouts) {
            checkoutSession.setStatus(CheckoutStatus.EXPIRED);
            checkoutSessionRepository.save(checkoutSession);
        }
    }

    private void userCheck(long checkoutId, Long userId) {
        CheckoutSession checkoutSession = checkoutSessionRepository.findById(checkoutId)
            .orElseThrow(() -> new IllegalArgumentException("Checkout session not found"));

        if (!checkoutSession.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User does not own this checkout session");
        }
    }

    //todo reserve and release tickets in cart during checkout lifecycle
}
