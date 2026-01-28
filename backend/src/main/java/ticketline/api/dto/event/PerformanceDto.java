package ticketline.api.dto.event;

import java.time.LocalDate;
import java.time.LocalTime;

public record PerformanceDto(
    Long performanceId,
    LocalDate date,
    LocalTime time,
    String city,
    String venue
) {}
