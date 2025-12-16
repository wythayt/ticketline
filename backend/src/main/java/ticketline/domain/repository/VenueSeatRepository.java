package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.seatmap.VenueSeat;

import java.util.List;

public interface VenueSeatRepository extends JpaRepository<VenueSeat, Long> {
    List<String> findVenueSeatBySeatId(Long seatId);
}
