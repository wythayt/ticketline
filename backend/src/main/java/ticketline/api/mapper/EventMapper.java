package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;

@Component
public class EventMapper {

    public PerformanceDto performanceToDto(Performance performance) {

        String city = "";
        String venue = "";

        if (performance.getLocation() != null && performance.getLocation().contains(" – ")) {
            String[] parts = performance.getLocation().split(" – ");
            city = parts[0];
            venue = parts.length > 1 ? parts[1] : "";
        }

        return new PerformanceDto(
            performance.getPerformanceId(),
            performance.getDate(),
            performance.getTime(),
            performance.getPrice(),
            city,
            venue,
            performance.getAvailableTickets()
        );
    }


    public EventDto eventToDto(Event event) {
        return new EventDto(
            event.getEventId(),
            event.getTitle(),
            event.getDescription(),
            event.getImage(),
            event.getDuration(),
            event.getOrganizationName()
        );
    }
}
