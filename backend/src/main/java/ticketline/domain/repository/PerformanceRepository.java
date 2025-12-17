package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Performance;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    Performance findByPerformanceId(Long performanceId);
}
