package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.NewsUserStatus;

import java.util.Optional;

/**
 * Repository for persisting news read status.
 */
public interface NewsUserStatusRepository extends JpaRepository<NewsUserStatus, Long> {

    /**
     * Finds read status entry for a given news and user.
     *
     * @param newsId news identifier
     * @param userEmail user email
     * @return existing status or empty
     */
    Optional<NewsUserStatus> findByNewsIdAndUserEmail(Long newsId, String userEmail);

    void deleteAllByUserEmail(String userEmail);
}
