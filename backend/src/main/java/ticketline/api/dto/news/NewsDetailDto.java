package ticketline.api.dto.news;

/**
 * Detail DTO for a single news item.
 */

public record NewsDetailDto(
    Long id,
    String title,
    String imageUrl,
    String publicationDate,
    String summary,
    String fullText,
    boolean read
) {}
