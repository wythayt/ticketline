package ticketline.application.impl;

import org.springframework.stereotype.Component;
import ticketline.api.dto.MerchDto;
import ticketline.api.mapper.MerchMapper;
import ticketline.application.MerchService;
import ticketline.domain.repository.MerchRepository;

import java.util.List;

@Component
public class MerchServiceImpl implements MerchService {
    private final MerchRepository merchRepository;
    private final MerchMapper merchMapper;

    public MerchServiceImpl(MerchRepository merchRepository, MerchMapper merchMapper) {
        this.merchRepository = merchRepository;
        this.merchMapper = new MerchMapper();
    }

    @Override
    public List<MerchDto> getAllMerch() {
        return merchRepository.findAll().stream()
            .map(merchMapper::merchToDto)
            .toList();
    }
}
