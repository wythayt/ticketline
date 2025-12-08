package ticketline.api.dto;

import ticketline.domain.model.Performance;

import java.time.LocalDate;
import java.time.LocalTime;

public record PerformanceDto(
    long performanceId,
    LocalDate date,
    LocalTime time,
    double price,
    String city,
    String venue,
    int availableTickets
) {}
