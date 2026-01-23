package ticketline.api.dto.event;

public record EventCreationDto(
    String title,
    String description,
    String category,
    long duration,
    String OrganizationName
) {}
