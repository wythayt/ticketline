package ticketline.domain.repository;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

@Component
public class SearchPricingRepository {

    private final PerformanceRepository performanceRepository;
    private final SeatmapSectorJpaRepository seatmapSectorRepo;
    private final SeatmapSeatJpaRepository seatmapSeatRepo;

    public SearchPricingRepository(
        PerformanceRepository performanceRepository,
        SeatmapSectorJpaRepository seatmapSectorRepo,
        SeatmapSeatJpaRepository seatmapSeatRepo
    ) {
        this.performanceRepository = performanceRepository;
        this.seatmapSectorRepo = seatmapSectorRepo;
        this.seatmapSeatRepo = seatmapSeatRepo;
    }

    public Map<Long, Double> findMinPriceByEventIds(List<Long> eventIds) {
        Map<Long, Double> out = new HashMap<>();

        BiConsumer<Long, Double> putMin = (eventId, price) -> {
            if (eventId == null || price == null) return;
            out.merge(eventId, price, Math::min);
        };

        performanceRepository.minStandingPriceByEventIds(eventIds)
            .forEach(r -> putMin.accept(r.getEventId(), r.getMinPrice()));

        seatmapSectorRepo.minSectorPriceByEventIds(eventIds)
            .forEach(r -> putMin.accept(r.getEventId(), r.getMinPrice()));

        seatmapSeatRepo.minSeatPriceByEventIds(eventIds)
            .forEach(r -> putMin.accept(r.getEventId(), r.getMinPrice()));

        return out;
    }

    public Map<Long, Double> findMinPriceByPerformanceIds(List<Long> performanceIds) {
        Map<Long, Double> out = new HashMap<>();

        BiConsumer<Long, Double> putMin = (perfId, price) -> {
            if (perfId == null || price == null) return;
            out.merge(perfId, price, Math::min);
        };

        performanceRepository.minStandingPriceByPerformanceIds(performanceIds)
            .forEach(r -> putMin.accept(r.getPerformanceId(), r.getMinPrice()));

        seatmapSectorRepo.minSectorPriceByPerformanceIds(performanceIds)
            .forEach(r -> putMin.accept(r.getPerformanceId(), r.getMinPrice()));

        seatmapSeatRepo.minSeatPriceByPerformanceIds(performanceIds)
            .forEach(r -> putMin.accept(r.getPerformanceId(), r.getMinPrice()));

        return out;
    }

}

