package ticketline.api.mapper;

import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.domain.model.News;


/**
 * Mapper for converting News entities to DTOs.
 */
public final class NewsMapper {

    private NewsMapper() {
        // utility class
    }

    /**
     * Maps News entity to summary DTO.
     * @param news news entity
     * @param read read status for current user
     * @return summary DTO
     */
    public static NewsSummaryDto toSummaryDto(News news, boolean read) {
        return new NewsSummaryDto(
            news.getId(),
            news.getTitle(),
            normalizeMediaPath(news.getImageUrl()),
            news.getPublicationDate().toString(),
            news.getSummary(),
            read
        );
    }

    /**
     * Maps News entity to detail DTO.
     * @param news news entity
     * @param read read status for current user
     * @return detail DTO
     */
    public static NewsDetailDto toDetailDto(News news, boolean read) {
        return new NewsDetailDto(
            news.getId(),
            news.getTitle(),
            normalizeMediaPath(news.getImageUrl()),
            news.getPublicationDate().toString(),
            news.getSummary(),
            news.getFullText(),
            read
        );
    }

    public static News toNews(CreateNewsRequestDto dto, String imageUrl) {
        News news = new News();
        news.setImageUrl(normalizeMediaPath(imageUrl));
        news.setFullText(dto.fullText());
        news.setTitle(dto.title());
        news.setSummary(dto.summary());
        return news;
    }

    private static String normalizeMediaPath(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        if (value.startsWith("/media/")) {
            return value;
        }
        return "/media/" + value;
    }
}
