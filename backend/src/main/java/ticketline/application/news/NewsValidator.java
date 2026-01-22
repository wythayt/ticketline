package ticketline.application.news;

import ticketline.api.dto.admin.CreateNewsRequestDto;

/**
 *
 */
public interface NewsValidator {

    /**
     *
     * @param dto
     */
    void validateNews(CreateNewsRequestDto dto);
}
