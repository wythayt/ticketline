package ticketline.infrastructure.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.PerformanceDto;
import ticketline.domain.model.Performance;

@Component
public class EventMapper {

    public PerformanceDto performanceToDto(Performance performance) {
        return new PerformanceDto(
            performance.getPerformanceId(),
            performance.getDate(),
            performance.getTime(),
            performance.getPrice(),
            performance.getAvailableTickets()
        );
    }
}
