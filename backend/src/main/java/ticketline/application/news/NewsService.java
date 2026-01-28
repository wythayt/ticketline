package ticketline.application.news;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;

import java.util.List;

/**
 * Service for managing news for users and admins.
 */
public interface NewsService {

    /**
     * Returns public news list (no read/unread status).
     * Accessible for unauthenticated users.
     *
     * @return list of public news summaries
     */
    List<NewsSummaryDto> findPublic();

    /**
     * Returns paginated public news list (no read/unread status).
     * Useful for UI pagination and search screens.
     *
     * @param pageable pagination and sorting parameters
     * @return page of public news summaries
     */
    Page<NewsSummaryDto> findPublic(Pageable pageable);

    /**
     * Returns unread news for a given user.
     *
     * @param userEmail authenticated user email
     * @return list of unread news summaries
     */
    List<NewsSummaryDto> findUnreadByUser(String userEmail);

    /**
     * Returns paginated unread news for a given user.
     *
     * @param userEmail authenticated user email
     * @param pageable  pagination and sorting parameters
     * @return page of unread news summaries
     */
    Page<NewsSummaryDto> findUnreadByUser(String userEmail, Pageable pageable);

    /**
     * Returns read (archived) news for a given user.
     *
     * @param userEmail authenticated user email
     * @return list of read news summaries
     */
    List<NewsSummaryDto> findReadByUser(String userEmail);

    /**
     * Returns paginated read (archived) news for a given user.
     * Intended for "Past News" or "Archive" screens.
     *
     * @param userEmail authenticated user email
     * @param pageable  pagination and sorting parameters
     * @return page of read news summaries
     */
    Page<NewsSummaryDto> findReadByUser(String userEmail, Pageable pageable);

    /**
     * Returns detail for a single news item for an authenticated user.
     * May apply user-specific side effects (e.g. mark as read).
     *
     * @param newsId    news identifier
     * @param userEmail authenticated user email
     * @return detailed news DTO or {@code null} if not found
     */
    NewsDetailDto findDetail(Long newsId, String userEmail);

    /**
     * Returns public detail for a single news item.
     * No user-specific side effects, accessible for guests.
     *
     * @param newsId news identifier
     * @return detailed news DTO or {@code null} if not found
     */
    NewsDetailDto findPublicDetail(Long newsId);

    /**
     * Creates a new news entry (admin).
     *
     * @param request request payload
     * @param image   image file
     * @return id of created news item
     */
    Long create(CreateNewsRequestDto request, MultipartFile image);
}
