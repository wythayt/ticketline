package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.seatmap.VenueLayout;

public interface VenueLayoutRepository extends JpaRepository<VenueLayout, Long> {
}
