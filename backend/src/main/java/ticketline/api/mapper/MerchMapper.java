package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.MerchDto;
import ticketline.domain.model.Merch;

@Component
public class MerchMapper {
    public MerchDto merchToDto(Merch merch) {
        if (merch == null) {
            return null;
        }

        MerchDto dto = new MerchDto();
        dto.setId(merch.getMerchId());
        dto.setTitle(merch.getTitle());
        dto.setDescription(merch.getDescription());
        dto.setPrice(merch.getPrice());
        dto.setQuantity(merch.getQuantity());
        dto.setImageId(merch.getImageId());
        dto.setPriceType(merch.getPriceType() != null ? merch.getPriceType().name() : null);
        return dto;
    }
}
