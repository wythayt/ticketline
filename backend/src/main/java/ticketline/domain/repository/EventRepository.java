package ticketline.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Event;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;


public interface EventRepository extends JpaRepository<Event, Long> {
    Event findByEventId(Long eventId);

    List<Event> findByCategory(EventCategory category);
}
