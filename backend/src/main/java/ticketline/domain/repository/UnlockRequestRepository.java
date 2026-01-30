package ticketline.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.domain.model.UnlockRequest;

import java.util.List;

/*
 * Repository interface for managing UnlockRequest entities.
 */
public interface UnlockRequestRepository extends JpaRepository<UnlockRequest, Long>{

    /**
     * Checks if an unlock request exists for a given user ID and status.
     *
     * @param userId the ID of the user
     * @param status the status of the unlock request
     * @return true if an unlock request exists, false otherwise
     */
    boolean existsByUserIdAndStatus(Long userId, UnlockRequestStatus status);

    /**
     * Finds the most recent unlock request for a given user ID and status.
     *
     * @param userId the ID of the user
     * @param status the status of the unlock request
     * @return the most recent UnlockRequest
     */
    UnlockRequest findFirstByUserIdAndStatusOrderByCreatedAtDesc(Long userId, UnlockRequestStatus status);

    /**
     * Finds all unlock requests with a given status, ordered by creation date descending.
     *
     * @param status the status of the unlock requests
     * @return a list of UnlockRequests
     */
    List<UnlockRequest> findAllByStatusOrderByCreatedAtDesc(UnlockRequestStatus status);

    /**
     * Finds all unlock requests, ordered by creation date descending.
     *
     * @return a list of UnlockRequests
     */
    List<UnlockRequest> findAllByOrderByCreatedAtDesc();

    /**
     * Finds all unlock requests with a given status, paginated.
     *
     * @param status the status of the unlock requests
     * @param pageable pagination information
     * @return a page of UnlockRequests
     */
    Page<UnlockRequest> findAllByStatus(UnlockRequestStatus status, Pageable pageable);

    /**
     * Finds all unlock requests with a given status and resolved by a specific user, paginated.
     *
     * @param status the status of the unlock requests
     * @param resolvedBy the user who resolved the requests
     * @param pageable pagination information
     * @return a page of UnlockRequests
     */
    Page<UnlockRequest> findAllByStatusAndResolvedByIgnoreCase(
        UnlockRequestStatus status,
        String resolvedBy,
        Pageable pageable
    );

    /**
     * Deletes unlock requests by user ID.
     *
     * @param userId the ID of the user
     */
    void deleteByUserId(Long userId);

    /**
     * Finds all unlock requests for active (not deleted) users, paginated.
     *
     * @param pageable pagination information
     * @return a page of UnlockRequests
     */
    @Query("""
        select ur from UnlockRequest ur
        join User u on u.id = ur.userId
        where u.deleted = false
        """)
    Page<UnlockRequest> findAllActiveUsers(Pageable pageable);

    /**
     * Finds all unlock requests with a given status for active (not deleted) users, paginated.
     *
     * @param status the status of the unlock requests
     * @param pageable pagination information
     * @return a page of UnlockRequests
     */
    @Query("""
        select ur from UnlockRequest ur
        join User u on u.id = ur.userId
        where u.deleted = false
        and ur.status = :status
        """)
    Page<UnlockRequest> findAllByStatusActiveUsers(
        @Param("status") UnlockRequestStatus status,
        Pageable pageable
    );

    /**
     * Finds all unlock requests with a given status and resolved by a specific user for active (not deleted) users, paginated.
     *
     * @param status the status of the unlock requests
     * @param resolvedBy the user who resolved the requests
     * @param pageable pagination information
     * @return a page of UnlockRequests
     */
    @Query("""
        select ur from UnlockRequest ur
        join User u on u.id = ur.userId
        where u.deleted = false
        and ur.status = :status
        and lower(ur.resolvedBy) = lower(:resolvedBy)
        """)
    Page<UnlockRequest> findAllByStatusAndResolvedByActiveUsers(
        @Param("status") UnlockRequestStatus status,
        @Param("resolvedBy") String resolvedBy,
        Pageable pageable
    );
}
