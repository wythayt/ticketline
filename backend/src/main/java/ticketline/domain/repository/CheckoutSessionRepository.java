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

    /**
     * Finds a checkout session by its unique identifier.
     *
     * @param id the unique identifier of the checkout session
     * @return the checkout session with the specified id
     */
    CheckoutSession findCheckoutSessionById(Long id);

    /**
     * Deletes all checkout sessions associated with the given user.
     *
     * @param user the user whose checkout sessions are to be deleted
     */
    void deleteByUser(User user);

    /**
     * Expires all open checkout sessions for a specific user by setting their
     * expiration time to the current timestamp.
     *
     * @param userId the ID of the user whose checkout sessions are to be expired
     * @param status the status indicating open checkout sessions
     * @param now    the current timestamp to set as the expiration time
     */
    @Modifying
    @Query("" +
        "update CheckoutSession cs " +
        "set cs.expiresAt = :now " +
        "where cs.user.id = :userId and cs.status = :status" +
        "")
    void expireAllOpenByUserId(@Param("userId") long userId,
                              @Param("status") CheckoutStatus status,
                              @Param("now") LocalDateTime now);

    /**
     * Finds all ticket IDs associated with open reservation checkout sessions
     * for a specific user.
     *
     * @param userId the ID of the user whose open reservation ticket IDs are to be found
     * @return a list of ticket IDs from open reservation checkout sessions
     */
    @Query("""
    select cs.ticketInfo.id
    from CheckoutSession cs
    where cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
      and cs.checkoutType = ticketline.infrastructure.Types.CheckoutType.RESERVATION
      and cs.user.id = :userId
      and cs.ticketInfo is not null
""")
    List<Long> findOpenReservationTicketIdsByUserId(@Param("userId") Long userId);

    /**
     * Checks if there exists an open cart checkout session for a specific user.
     *
     * @param userId the ID of the user to check for an open cart checkout session
     * @return true if an open cart checkout session exists for the user, false otherwise
     */
    @Query("""
    select count(cs) > 0
    from CheckoutSession cs
    where cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
      and cs.checkoutType = ticketline.infrastructure.Types.CheckoutType.CARTCHECKOUT
      and cs.user.id = :userId
""")
    boolean existsOpenCartCheckoutByUserId(@Param("userId") Long userId);

    /**
     * Finds the most recent checkout session for a user with a specific status and type.
     *
     * @param userId       the ID of the user
     * @param status       the status of the checkout session
     * @param checkoutType the type of the checkout session
     * @return the most recent checkout session matching the criteria
     */
    CheckoutSession findFirstByUser_IdAndStatusAndCheckoutTypeOrderByCreatedAtDesc(
        Long userId,
        CheckoutStatus status,
        CheckoutType checkoutType
    );
}
