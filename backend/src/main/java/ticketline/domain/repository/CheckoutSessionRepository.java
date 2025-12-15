package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ticketline.domain.model.CheckoutSession;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckoutSessionRepository extends JpaRepository<CheckoutSession, Long> {

    List<CheckoutSession> findAllOpenExpired(LocalDateTime now);
}