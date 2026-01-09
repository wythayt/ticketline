package ticketline.api.dto.news;

/**
 * Request DTO used by admin to create news.
 */

public record CreateNewsRequest(
    String title,
    String imageUrl,
    String publicationDate,
    String summary,
    String fullText
) {}