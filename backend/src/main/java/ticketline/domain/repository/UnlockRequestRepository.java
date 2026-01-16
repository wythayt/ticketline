package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.domain.model.UnlockRequest;

import java.util.List;

public interface UnlockRequestRepository extends JpaRepository<UnlockRequest, Long>{

    boolean existsByUserIdAndStatus(Long userId, UnlockRequestStatus status);

    UnlockRequest findFirstByUserIdAndStatusOrderByCreatedAtDesc(Long userId, UnlockRequestStatus status);

    List<UnlockRequest> findAllByStatusOrderByCreatedAtDesc(UnlockRequestStatus status);

    List<UnlockRequest> findAllByOrderByCreatedAtDesc();

    void deleteByUserId(Long userId);
}
