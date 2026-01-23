package ticketline.application.news;

import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;

/**
 * Validator for news creation requests.
 */
public interface NewsValidator {

    /**
     * Validates the news creation request DTO and image.
     *
     * @param dto the news creation request DTO
     * @param image the associated image file
     */
    void validateNews(CreateNewsRequestDto dto, MultipartFile image);
}
