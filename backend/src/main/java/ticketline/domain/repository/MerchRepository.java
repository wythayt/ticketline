package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.Merch;

public interface MerchRepository extends JpaRepository<Merch, Long> {
}
