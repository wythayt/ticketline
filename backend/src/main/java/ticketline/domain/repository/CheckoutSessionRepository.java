package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.CheckoutSession;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.CheckoutType;
import ticketline.domain.model.User;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckoutSessionRepository extends JpaRepository<CheckoutSession, Long> {

    /**
     * Finds all checkout sessions that are still open but whose expiration time
     * has already passed.
     * <p>
     * These checkout sessions are no longer valid and should be transitioned
     * to the {@code EXPIRED} state by the cleanup logic.
     *
     * @param now the current timestamp used to determine expiration
     * @return a list of open checkout sessions that have expired
     */
    @Query("""
    select cs
    from CheckoutSession cs
    where cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
      and cs.expiresAt < :now
""")
    List<CheckoutSession> findAllOpenExpired(@Param("now") LocalDateTime now);

    CheckoutSession findCheckoutSessionById(Long id);

    void deleteByUser(User user);

    @Modifying
    @Query("" +
        "update CheckoutSession cs " +
        "set cs.expiresAt = :now " +
        "where cs.user.id = :userId and cs.status = :status" +
        "")
    void expireAllOpenByUserId(@Param("userId") long userId,
                              @Param("status") CheckoutStatus status,
                              @Param("now") LocalDateTime now);

    @Query("""
    select cs.ticketInfo.id
    from CheckoutSession cs
    where cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
      and cs.checkoutType = ticketline.infrastructure.Types.CheckoutType.RESERVATION
      and cs.user.id = :userId
      and cs.ticketInfo is not null
""")
    List<Long> findOpenReservationTicketIdsByUserId(@Param("userId") Long userId);

    @Query("""
    select count(cs) > 0
    from CheckoutSession cs
    where cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
      and cs.checkoutType = ticketline.infrastructure.Types.CheckoutType.CARTCHECKOUT
      and cs.user.id = :userId
""")
    boolean existsOpenCartCheckoutByUserId(@Param("userId") Long userId);

    CheckoutSession findFirstByUser_IdAndStatusAndCheckoutTypeOrderByCreatedAtDesc(
        Long userId,
        CheckoutStatus status,
        CheckoutType checkoutType
    );
}
