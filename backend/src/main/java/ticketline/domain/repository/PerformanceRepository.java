package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Performance;

import java.util.List;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    Performance findByPerformanceId(Long performanceId);

    List<Performance> findByEvent_EventId(Long eventId);
}
