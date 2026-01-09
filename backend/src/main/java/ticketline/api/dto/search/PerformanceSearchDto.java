package ticketline.api.dto.search;

import java.time.LocalDate;
import java.time.LocalTime;

public class PerformanceSearchDto {
    String eventName;
    String city;
    String venue;

    LocalDate date;
    Integer dateToleranceDays;

    LocalTime time;
    Integer timeToleranceMinutes;
    String query;
}
