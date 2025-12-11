package ticketline.api.dto;

import ticketline.domain.model.Performance;

import java.time.LocalDate;
import java.time.LocalTime;

public record PerformanceDto(
    Long performanceId,
    LocalDate date,
    LocalTime time,
    String city,
    String venue
) {}
