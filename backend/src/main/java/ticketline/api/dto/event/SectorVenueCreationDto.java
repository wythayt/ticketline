package ticketline.api.dto.event;

public record SectorVenueCreationDto(
    long performanceId,
    int[] capacities,
    double[] prices
) {
}
