package ticketline.api.mapper;

import org.mapstruct.Mapper;
import ticketline.api.dto.user_account.BillingAddressDto;
import ticketline.domain.model.BillingAddress;

@Mapper(componentModel = "spring")
public interface BillingAddressMapper {
    BillingAddressDto toDto(BillingAddress address);

    BillingAddress toEntity(BillingAddressDto dto);
}
