package ticketline.api.dto.user_account;

import java.util.List;

public record AccountOverviewDto(
    ProfileResponseDto profile,
    List<PaymentMethodDto> paymentMethods
) {
}
