package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.CheckoutDto;
import ticketline.domain.model.CheckoutSession;

@Component
public class CheckoutMapper {

    public CheckoutDto toDto(CheckoutSession session, int rewardPointsDiscount) {
        long secondsLeft = java.time.Duration.between(java.time.LocalDateTime.now(), session.getExpiresAt()).getSeconds();
        return new CheckoutDto(
            session.getId(),
            session.getStatus(),
            session.getExpiresAt(),
            secondsLeft,
            session.getTotalPrice(),
            rewardPointsDiscount,
            session.isNeedsAddress()
        );
    }
}
