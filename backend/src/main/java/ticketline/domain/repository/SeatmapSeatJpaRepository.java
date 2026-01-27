package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.seatmap.PerformanceSeat;

import java.util.List;

@Repository
public interface SeatmapSeatJpaRepository extends JpaRepository<PerformanceSeat, Long> {

    @Query("select ps from PerformanceSeat ps where ps.performance.performanceId = :performanceId")
    List<PerformanceSeat> findSeatsByPerformance(@Param("performanceId") long performanceId);

    @Query("""
    select ps
    from PerformanceSeat ps
    where ps.performance.performanceId = :performanceId
      and ps.performanceSeatId = :performanceSeatId
""")
    PerformanceSeat findSeat(
        @Param("performanceId") long performanceId,
        @Param("performanceSeatId") long performanceSeatId
    );

    @Query("""
           select min(ps.price)
           from PerformanceSeat ps
           where ps.performance.performanceId = :performanceId
             and ps.booked = false
           """)
    Double findMinAvailableSeatPrice(@Param("performanceId") Long performanceId);

    @Query("""
           select count(ps)
           from PerformanceSeat ps
           where ps.performance.performanceId = :performanceId
             and ps.booked = false
           """)
    Long countAvailableSeats(@Param("performanceId") Long performanceId);

    @Query("""
  select s.performance.event.eventId as eventId, min(s.price) as minPrice
  from PerformanceSeat s
  where s.performance.event.eventId in :eventIds
    and s.price is not null
    and s.booked = false
  group by s.performance.event.eventId
""")
    List<EventMinPriceProjection> minSeatPriceByEventIds(@Param("eventIds") List<Long> eventIds);


    @Query("""
  select s.performance.performanceId as performanceId, min(s.price) as minPrice
  from PerformanceSeat s
  where s.performance.performanceId in :perfIds
    and s.price is not null
    and s.booked = false
  group by s.performance.performanceId
""")
    List<PerformanceMinPriceProjection> minSeatPriceByPerformanceIds(@Param("perfIds") List<Long> perfIds);

}
