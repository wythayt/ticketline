package ticketline.domain.repository;

import org.springframework.stereotype.Repository;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;

import java.util.List;

@Repository
public interface SeatmapRepository {

    List<PerformanceSeat> findSeatsByPerformance(long performanceId);

    List<PerformanceSector> findSectorsByPerformance(long performanceId);

    void reserveSeat(long performanceSeatId);
    void releaseSeat(long performanceSeatId);

    void reserveSector(long performanceSectorId, int quantity);
    void releaseSector(long performanceSectorId, int quantity);

    int getStandingAvailability(long performanceId);
    void updateStandingAvailability(long performanceId, int newValue);

    boolean isSeatBooked(long seatId);

    void buySeat(long seatId);

    PerformanceSector findPerformanceSector(long performanceId, long sectorId);

    void buySector(long sectorId, int quantity);
}
