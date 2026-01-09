package ticketline.api.dto.search;

import ticketline.infrastructure.Types.EventCategory;

public class EventSearchDto {
    String name;
    EventCategory category;
    Integer durationMinutes;
    Integer durationToleranceMinutes;
    String keyword;
    String query;
}
