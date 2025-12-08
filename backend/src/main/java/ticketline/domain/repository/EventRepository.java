package ticketline.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RequestParam;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.domain.model.Event;

import java.util.stream.Stream;


public interface EventRepository extends JpaRepository<Event, Integer> {
    Event findByEventId(Long eventId);
}
