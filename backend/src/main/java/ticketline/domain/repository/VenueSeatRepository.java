package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.seatmap.VenueSeat;

public interface VenueSeatRepository extends JpaRepository<VenueSeat, Long> {
}
