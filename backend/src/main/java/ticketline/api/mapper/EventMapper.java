package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.infrastructure.Types.EventCategory;

import java.util.Locale;

@Component
public class EventMapper {

    public PerformanceDto performanceToDto(Performance performance) {
        return new PerformanceDto(
            performance.getPerformanceId(),
            performance.getDate(),
            performance.getTime(),
            performance.getCity(),
            performance.getVenue()
        );
    }


    public EventDto eventToDto(Event event) {
        return new EventDto(
            event.getEventId(),
            event.getTitle(),
            event.getDescription(),
            normalizeMediaPath(event.getImage()),
            event.getDuration(),
            event.getOrganizationName(),
            event.getCategory()
        );
    }

    public Event eventCreationDtoToEvent(EventCreationDto eventCreationDto, String imagePath) {
        Event event = new Event();
        event.setTitle(eventCreationDto.title());
        event.setDescription(eventCreationDto.description());
        event.setCategory(EventCategory.valueOf(
            eventCreationDto.category().toUpperCase(Locale.ROOT)
        ));
        event.setDuration(Math.toIntExact(eventCreationDto.duration()));
        event.setOrganizationName(eventCreationDto.OrganizationName());
        event.setImage(normalizeMediaPath(imagePath));
        return event;
    }

    public Performance performanceCreationDtoToPerformance(PerformanceCreationDto performanceDto) {
        Performance performance = new Performance();
        Event event = new Event();
        event.setEventId(performanceDto.eventId());
        performance.setEvent(event);
        performance.setDate(performanceDto.date());
        performance.setTime(performanceDto.time());
        performance.setCity(performanceDto.city());
        performance.setVenue(performanceDto.venue());
        return performance;
    }

    private String normalizeMediaPath(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        if (value.startsWith("/media/")) {
            return value;
        }
        return "/media/" + value;
    }
}
