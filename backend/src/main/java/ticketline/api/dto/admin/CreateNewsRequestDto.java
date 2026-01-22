package ticketline.api.dto.admin;

/**
 * Request DTO used by admin to create news.
 */

public record CreateNewsRequestDto(
    String title,
    String summary,
    String fullText
) {}