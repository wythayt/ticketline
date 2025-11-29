package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Performance;

public interface PerformanceRepository extends JpaRepository<Performance, Integer> {
    Performance findByPerformanceId(Long performanceId);
}
