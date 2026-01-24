package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.seatmap.PerformanceSector;

import java.util.List;

@Repository
public interface SeatmapSectorJpaRepository extends JpaRepository<PerformanceSector, Long> {

    @Query("select ps from PerformanceSector ps where ps.performance.performanceId = :performanceId")
    List<PerformanceSector> findSectorsByPerformance(@Param("performanceId") long performanceId);

    @Query("select ps from PerformanceSector ps where ps.performance.performanceId = :performanceId and ps.sector.sectorId = :sectorId")
    PerformanceSector findSector(@Param("performanceId") long performanceId, @Param("sectorId") long sectorId);

    @Query("""
           select min(ps.price)
           from PerformanceSector ps
           where ps.performance.performanceId = :performanceId
             and ps.available > 0
           """)
    Double findMinAvailableSectorPrice(@Param("performanceId") Long performanceId);

    @Query("""
           select sum(ps.available)
           from PerformanceSector ps
           where ps.performance.performanceId = :performanceId
             and ps.available > 0
           """)
    Long sumAvailableInSectors(@Param("performanceId") Long performanceId);

    @Query("""
  select ps.performance.event.eventId as eventId, min(ps.price) as minPrice
  from PerformanceSector ps
  where ps.performance.event.eventId in :eventIds
    and ps.price is not null
    and ps.available > 0
  group by ps.performance.event.eventId
""")
    List<EventMinPriceProjection> minSectorPriceByEventIds(@Param("eventIds") List<Long> eventIds);

    @Query("""
  select ps.performance.performanceId as performanceId, min(ps.price) as minPrice
  from PerformanceSector ps
  where ps.performance.performanceId in :perfIds
    and ps.price is not null
    and ps.available > 0
  group by ps.performance.performanceId
""")
    List<PerformanceMinPriceProjection> minSectorPriceByPerformanceIds(@Param("perfIds") List<Long> perfIds);

}
