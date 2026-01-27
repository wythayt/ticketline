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


    @Query("""
        select p
        from Performance p
        where p.event.eventId in :eventIds
          and (:date is null or p.date = :date)
          and (:time is null or p.time = :time)
          and (:city is null or lower(p.city) like lower(concat('%', :city, '%')))
          and (:venue is null or lower(p.venue) like lower(concat('%', :venue, '%')))
          and (:minPrice is null or p.standingPrice >= :minPrice)
          and (:maxPrice is null or p.standingPrice <= :maxPrice)
        order by p.event.title asc, p.date asc, p.time asc
    """)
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
