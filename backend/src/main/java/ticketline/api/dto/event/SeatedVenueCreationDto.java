package ticketline.api.dto.event;

public record SeatedVenueCreationDto(
    long performanceId,
    double[] prices
) {
}
