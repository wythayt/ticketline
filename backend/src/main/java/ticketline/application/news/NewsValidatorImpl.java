package ticketline.application.news;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.infrastructure.exception.unchecked.ValidationException;

@Component
public class NewsValidatorImpl implements NewsValidator {

    @Override
    public void validateNews(CreateNewsRequestDto dto, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ValidationException("News image cannot be empty");
        }
        if (dto == null) {
            throw new ValidationException("News cannot be null");
        }
        if (dto.title() == null || dto.title().isEmpty()) {
            throw new ValidationException("News title cannot be empty");
        }
        if (dto.title().length() > 120) {
            throw new ValidationException("News title is too long");
        }
        if (dto.summary() == null || dto.summary().isEmpty()) {
            throw new ValidationException("News summary cannot be empty");
        }
        if (dto.summary().length() > 400) {
            throw new ValidationException("News summary is too long");
        }
        if (dto.fullText() == null || dto.fullText().isEmpty()) {
            throw new ValidationException("News full text cannot be empty");
        }
    }
}
