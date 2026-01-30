package ticketline.application.unlock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.api.dto.unlock.UnlockResponseDto;

import java.util.List;

/**
 * Service interface for managing unlock requests.
 */
public interface UnlockRequestService {
    /**
     * Creates a new unlock request.
     *
     * @param dto the DTO containing unlock request details
     * @return the created UnlockResponseDto
     */
    UnlockResponseDto create(UnlockRequestCreateDto dto);

    /**
     * Lists all unlock requests.
     *
     * @return a list of UnlockRequestDto
     */
    List<UnlockRequestDto> list();

    /**
     * Lists unlock requests with pagination and filtering options.
     *
     * @param page the page number
     * @param size the page size
     * @param status the status to filter by
     * @param resolvedBy the admin who resolved the request
     * @param sortDirection the direction to sort the results
     * @return a paginated list of UnlockRequestDto
     */
    Page<UnlockRequestDto> list(int page, int size, UnlockRequestStatus status, String resolvedBy, Sort.Direction sortDirection);

    /**
     * Resolves an unlock request.
     *
     * @param id the ID of the unlock request
     * @param adminEmail the email of the admin resolving the request
     */
    void resolve(Long id, String adminEmail);

    /**
     * Retrieves an unlock request by its ID.
     *
     * @param id the ID of the unlock request
     * @return the UnlockRequestDto
     */
    UnlockRequestDto getById(Long id);
}
