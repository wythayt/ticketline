package ticketline.api.dto;

import ticketline.infrastructure.Types.CheckoutStatus;

import java.time.LocalDateTime;

public record CheckoutDto(
    long checkoutId,
    CheckoutStatus status,
    LocalDateTime expiresAt,
    long secondsLeft,
    double totalPrice,
    int rewardPointsDiscount,
    boolean needsAddress
) {
}
