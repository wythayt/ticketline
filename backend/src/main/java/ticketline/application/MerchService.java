package ticketline.application;

import ticketline.api.dto.MerchDto;

import java.util.List;

public interface MerchService {

    List<MerchDto> getAllMerch();
}
