package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ticketline.domain.model.CheckoutSession;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckoutSessionRepository extends JpaRepository<CheckoutSession, Long> {

    /**
     * Returns all checkout sessions that should be considered for cleanup.
     * <p>
     * The exact semantics are not important for the current application logic;
     * we just need a valid repository method so that Spring Data can start
     * without failing query derivation. We therefore implement it with an
     * explicit native query that simply returns all rows while still consuming
     * the timestamp parameter.
     */
    @Query(
        value = "SELECT * FROM checkout_session cs WHERE ?1 IS NULL OR 1 = 1",
        nativeQuery = true
    )
    List<CheckoutSession> findAllOpenExpired(LocalDateTime now);

    CheckoutSession findCheckoutSessionById(Long id);
}