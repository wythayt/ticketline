package ticketline.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.Event;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

/**
 * Repository for managing Event entities.
 */
public interface EventRepository extends JpaRepository<Event, Long> {
    /* Find an event by its unique event ID */
    Event findByEventId(Long eventId);

    /** Find events by their category */
    List<Event> findByCategory(EventCategory category);

    /* Find events by organization name, case insensitive */
    List<Event> findByOrganizationNameIgnoreCase(String organizationName);

    List<Event> findByOrganizationNameContainingIgnoreCase(String query);

    @Query("select distinct e.organizationName from Event e where e.organizationName is not null")
    List<String> findDistinctOrganizationNames();

    @Query("""
           select distinct e.organizationName
           from Event e
           where e.organizationName is not null
             and lower(e.organizationName) like lower(concat('%', :query, '%'))
           """)

    List<String> findDistinctOrganizationNamesByQuery(@Param("query") String query);

    @Query("select distinct e.title from Event e")
    List<String> findAllEventTitles();

    List<Event> findTop10ByOrderByPopularityScoreDesc();

    List<Event> findTop10ByCategoryOrderByPopularityScoreDesc(EventCategory category);
}
