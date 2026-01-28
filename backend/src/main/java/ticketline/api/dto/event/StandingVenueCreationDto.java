package ticketline.api.dto.event;

public record StandingVenueCreationDto(
    long performanceId,
    double price,
    int capacity
) {
}
