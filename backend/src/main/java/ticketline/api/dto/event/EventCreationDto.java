package ticketline.api.dto.event;

public record EventCreationDto(
    String title,
    String description,
    String category,
    byte[] image,
    long duration,
    String OrganizationName
) {}
