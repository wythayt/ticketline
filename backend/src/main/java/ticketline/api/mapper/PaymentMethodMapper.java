package ticketline.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.domain.model.PaymentMethod;

@Mapper(componentModel = "spring", uses = {BillingAddressMapper.class})
public interface PaymentMethodMapper {
    @Mapping(source = "paymentRef", target = "paymentRef")
    @Mapping(source = "brand", target = "brand")
    @Mapping(source = "last4", target = "last4")
    @Mapping(source = "expMonth", target = "expiryMonth")
    @Mapping(source = "expYear", target = "expiryYear")
    @Mapping(source = "billingAddress", target = "billingAddress")
    PaymentMethodDto toDto(PaymentMethod pm);
}
