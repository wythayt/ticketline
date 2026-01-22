package ticketline.application.news;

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
     */
    List<NewsSummaryDto> findPublic();

    /**
     * Returns unread news for a given user.
     *
     * @param userEmail authenticated user email
     * @return list of unread news summaries
     */
    List<NewsSummaryDto> findUnreadByUser(String userEmail);

    /**
     * Returns read (archived) news for a given user.
     *
     * @param userEmail authenticated user email
     * @return list of read news summaries
     */
    List<NewsSummaryDto> findReadByUser(String userEmail);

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
     * Creates a new news entry.
     *
     * @param request request payload
     * @return id of created news item
     */
    Long create(CreateNewsRequestDto request, MultipartFile image);
}
