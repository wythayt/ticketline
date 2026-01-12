package ticketline.application.unlock;

import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockResponseDto;

import java.util.List;

public interface UnlockRequestService {
    UnlockResponseDto create(UnlockRequestCreateDto dto);
    List<UnlockRequestDto> list();
    void resolve(Long id, String adminEmail);
    UnlockRequestDto getById(Long id);
}
