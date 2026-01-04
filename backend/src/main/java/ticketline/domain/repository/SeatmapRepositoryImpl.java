package ticketline.domain.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;

import java.util.List;

@Repository
@Transactional
public class SeatmapRepositoryImpl implements SeatmapRepository {

    private final SeatmapSeatJpaRepository seatRepo;
    private final SeatmapSectorJpaRepository sectorRepo;
    private final PerformanceRepository performanceRepo;

    public SeatmapRepositoryImpl(
        SeatmapSeatJpaRepository seatRepo,
        SeatmapSectorJpaRepository sectorRepo,
        PerformanceRepository performanceRepo
    ) {
        this.seatRepo = seatRepo;
        this.sectorRepo = sectorRepo;
        this.performanceRepo = performanceRepo;
    }

    @Override
    public List<PerformanceSeat> findSeatsByPerformance(long performanceId) {
        return seatRepo.findSeatsByPerformance(performanceId);
    }

    @Override
    public List<PerformanceSector> findSectorsByPerformance(long performanceId) {
        return sectorRepo.findSectorsByPerformance(performanceId);
    }

    @Override
    public void reserveSeat(long performanceSeatId) {
        PerformanceSeat ps = seatRepo.findById(performanceSeatId).orElseThrow();
        ps.setBooked(true);
        seatRepo.save(ps);
    }

    @Override
    public void releaseSeat(long performanceSeatId) {
        PerformanceSeat ps = seatRepo.findById(performanceSeatId).orElseThrow();
        ps.setBooked(false);
        seatRepo.save(ps);
    }

    @Override
    public void reserveSector(long performanceSectorId, int quantity) {
        PerformanceSector ps = sectorRepo.findById(performanceSectorId).orElseThrow();
        ps.setAvailable(ps.getAvailable() - quantity);
        sectorRepo.save(ps);
    }

    @Override
    public void releaseSector(long performanceSectorId, int quantity) {
        PerformanceSector ps = sectorRepo.findById(performanceSectorId).orElseThrow();
        ps.setAvailable(ps.getAvailable() + quantity);
        sectorRepo.save(ps);
    }

    @Override
    public int getStandingAvailability(long performanceId) {
        // STANDING is stored in Performance.availableTickets
        return performanceRepo.findByPerformanceId(performanceId).getStandingAvailability();
    }

    @Override
    public void updateStandingAvailability(long performanceId, int newValue) {
        Performance performance = performanceRepo.findByPerformanceId(performanceId);
        performance.setStandingAvailability(newValue);
        performanceRepo.save(performance);

        // Keep "Standing Area" sector (if present) in sync for seatmap rendering.
        List<PerformanceSector> sectors = sectorRepo.findSectorsByPerformance(performanceId);
        if (sectors == null || sectors.isEmpty()) {
            return;
        }
        for (PerformanceSector ps : sectors) {
            String name = ps.getSector() != null ? ps.getSector().getName() : null;
            if ("Standing Area".equalsIgnoreCase(name)) {
                ps.setAvailable(newValue);
                sectorRepo.save(ps);
            }
        }
    }

    @Override
    public boolean isSeatBooked(long seatId) {
        PerformanceSeat ps = seatRepo.findById(seatId).orElseThrow();
        return ps.isBooked();
    }

    @Override
    public void buySeat(long seatId) {
        PerformanceSeat ps = seatRepo.findById(seatId).orElseThrow();
        ps.setBooked(true);
        seatRepo.save(ps);
    }

    @Override
    public PerformanceSector findPerformanceSector(long performanceId, long sectorId) {
        return sectorRepo.findSector(performanceId, sectorId);
    }

    @Override
    public void buySector(long sectorId, int quantity) {
        PerformanceSector ps = sectorRepo.findById(sectorId).orElseThrow();
        ps.setAvailable(ps.getAvailable() - quantity);
        sectorRepo.save(ps);
    }
}
