package ticketline.application.unlock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.api.dto.unlock.UnlockResponseDto;

import java.util.List;

public interface UnlockRequestService {
    UnlockResponseDto create(UnlockRequestCreateDto dto);
    List<UnlockRequestDto> list();
    Page<UnlockRequestDto> list(int page, int size, UnlockRequestStatus status, String resolvedBy, Sort.Direction sortDirection);
    void resolve(Long id, String adminEmail);
    UnlockRequestDto getById(Long id);
}
