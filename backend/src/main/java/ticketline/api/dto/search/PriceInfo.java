package ticketline.api.dto.search;

import ticketline.infrastructure.Types.VenueType;

public record PriceInfo(
    Double fromPrice,
    Integer availability,
    VenueType venueType
) {}