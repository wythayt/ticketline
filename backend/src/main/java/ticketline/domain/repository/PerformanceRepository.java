package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.Performance;

import java.util.List;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    Performance findByPerformanceId(Long performanceId);

    List<Performance> findByEvent_EventId(Long eventId);

    List<Performance> findByCityIgnoreCaseAndVenueIgnoreCase(String city, String venue);

    @Query("""
           select distinct p.city, p.venue
           from Performance p
           where p.city is not null and p.venue is not null
           """)
    List<Object[]> findDistinctLocations();

    @Query("""
           select distinct p.city, p.venue
           from Performance p
           where p.city is not null and p.venue is not null
             and lower(p.city) like lower(concat('%', :city, '%'))
             and lower(p.venue) like lower(concat('%', :venue, '%'))
           """)
    List<Object[]> findDistinctLocationsByCityAndVenue(
        @Param("city") String city,
        @Param("venue") String venue
    );
}
