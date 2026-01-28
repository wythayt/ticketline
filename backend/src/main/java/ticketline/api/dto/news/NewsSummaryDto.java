package ticketline.api.dto.news;

/**
 * Summary DTO for news items shown in lists.
 */

public record NewsSummaryDto(
    Long id,
    String title,
    String imageUrl,
    String publicationDate,
    String summary,
    boolean read
) {}

