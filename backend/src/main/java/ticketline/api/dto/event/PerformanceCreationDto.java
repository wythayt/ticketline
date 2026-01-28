package ticketline.api.dto.event;

import java.time.LocalDate;
import java.time.LocalTime;

public record PerformanceCreationDto(
    long eventId,
    LocalDate date,
    LocalTime time,
    String city,
    String venue
) {
}
