package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.Performance;

import java.time.LocalDate;
import java.time.LocalTime;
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

    @Query(value = """
           select distinct p.city, p.venue
           from performance p
           where p.city is not null and p.venue is not null
             and p.city ilike ('%' || coalesce(CAST(:city AS TEXT), '') || '%')
             and p.venue ilike ('%' || coalesce(CAST(:venue AS TEXT), '') || '%')
           """, nativeQuery = true)
    List<Object[]> findDistinctLocationsByCityAndVenue(
        @Param("city") String city,
        @Param("venue") String venue
    );


    @Query(value = """
        select p.*
        from performance p
        join event e on e.event_id = p.event_id
        where p.event_id in (:eventIds)
          and p.date = coalesce(CAST(:date AS DATE), p.date)
          and p.time = coalesce(CAST(:time AS TIME), p.time)
          and p.city ilike ('%' || coalesce(CAST(:city AS TEXT), '') || '%')
          and p.venue ilike ('%' || coalesce(CAST(:venue AS TEXT), '') || '%')
          and p.standing_price >= coalesce(CAST(:minPrice AS DOUBLE PRECISION), p.standing_price)
          and p.standing_price <= coalesce(CAST(:maxPrice AS DOUBLE PRECISION), p.standing_price)
        order by e.title asc, p.date asc, p.time asc
    """, nativeQuery = true)
    List<Performance> findByEventIdsWithFilters(
        @Param("eventIds") List<Long> eventIds,
        @Param("date") LocalDate date,
        @Param("time") LocalTime time,
        @Param("city") String city,
        @Param("venue") String venue,
        @Param("minPrice") Double minPrice,
        @Param("maxPrice") Double maxPrice
    );

    @Query("""
  select p.event.eventId as eventId, min(p.standingPrice) as minPrice
  from Performance p
  where p.event.eventId in :eventIds
    and p.standingPrice is not null
    and p.standingAvailability > 0
  group by p.event.eventId
""")
    List<EventMinPriceProjection> minStandingPriceByEventIds(@Param("eventIds") List<Long> eventIds);


    @Query("""
    select p.performanceId as performanceId, min(p.standingPrice) as minPrice
    from Performance p
    where p.performanceId in :perfIds
      and p.standingPrice is not null
      and p.standingAvailability is not null
      and p.standingAvailability > 0
    group by p.performanceId
  """)
    List<PerformanceMinPriceProjection> minStandingPriceByPerformanceIds(@Param("perfIds") List<Long> perfIds);
}
