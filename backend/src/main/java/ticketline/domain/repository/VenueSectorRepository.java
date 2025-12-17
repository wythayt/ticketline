package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.seatmap.VenueSector;

public interface VenueSectorRepository extends JpaRepository<VenueSector, Long> {
    VenueSector findVenueSectorBySectorId(Long sectorId);
}
