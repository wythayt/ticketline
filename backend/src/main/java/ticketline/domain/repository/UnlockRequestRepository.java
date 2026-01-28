package ticketline.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.domain.model.UnlockRequest;

import java.util.List;

public interface UnlockRequestRepository extends JpaRepository<UnlockRequest, Long>{

    boolean existsByUserIdAndStatus(Long userId, UnlockRequestStatus status);

    UnlockRequest findFirstByUserIdAndStatusOrderByCreatedAtDesc(Long userId, UnlockRequestStatus status);

    List<UnlockRequest> findAllByStatusOrderByCreatedAtDesc(UnlockRequestStatus status);

    List<UnlockRequest> findAllByOrderByCreatedAtDesc();

    Page<UnlockRequest> findAllByStatus(UnlockRequestStatus status, Pageable pageable);

    Page<UnlockRequest> findAllByStatusAndResolvedByIgnoreCase(
        UnlockRequestStatus status,
        String resolvedBy,
        Pageable pageable
    );

    void deleteByUserId(Long userId);

    @Query("""
        select ur from UnlockRequest ur
        join User u on u.id = ur.userId
        where u.deleted = false
        """)
    Page<UnlockRequest> findAllActiveUsers(Pageable pageable);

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
