package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.NewsUserStatus;

import java.util.List;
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

    /**
     * Returns all read status entries for a user.
     * @param userEmail user email
     * @return list of status entries
     */
    List<NewsUserStatus> findAllByUserEmail(String userEmail);

    /**
     * Deletes all read status entries for a user.
     * @param userEmail user email
     */
    void deleteAllByUserEmail(String userEmail);
}
