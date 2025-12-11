package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.seatmap.PerformanceSector;

import java.util.List;

@Repository
public interface SeatmapSectorJpaRepository extends JpaRepository<PerformanceSector, Long> {

    @Query("select ps from PerformanceSector ps where ps.performance.performanceId = :performanceId")
    List<PerformanceSector> findSectorsByPerformance(long performanceId);

    @Query("select ps from PerformanceSector ps where ps.performance.performanceId = :performanceId and ps.sector.id = :sectorId")
    PerformanceSector findSector(long performanceId, long sectorId);
}
