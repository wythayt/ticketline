package ticketline.application.news;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;

/**
 * News use-cases for public and authenticated views.
 */
public interface NewsService {

    /**
     * Returns public news list as a page (no user-specific read/unread status).
     *
     * @param pageable pagination and sorting information
     * @return page of public news summaries
     */
    Page<NewsSummaryDto> findPublic(Pageable pageable);

    /**
     * Returns public detail view for guests (no read-status changes).
     *
     * @param newsId news identifier
     * @return detail DTO or {@code null} if not found
     */
    NewsDetailDto findPublicDetail(Long newsId);

    /**
     * Returns unread news for the given user as a page.
     *
     * @param userEmail authenticated user email
     * @param pageable pagination and sorting information
     * @return page of unread news summaries
     */
    Page<NewsSummaryDto> findUnreadByUser(String userEmail, Pageable pageable);

    /**
     * Returns read news for the given user as a page.
     *
     * @param userEmail authenticated user email
     * @param pageable pagination and sorting information
     * @return page of read news summaries
     */
    Page<NewsSummaryDto> findReadByUser(String userEmail, Pageable pageable);

    /**
     * Returns detail view and marks the news as read for the user.
     *
     * @param newsId news identifier
     * @param userEmail authenticated user email
     * @return detailed DTO or {@code null} if not found
     */
    NewsDetailDto findDetail(Long newsId, String userEmail);

    /**
     * Creates a new news entry.
     *
     * @param request request payload
     * @param image required image payload
     * @return id of created item
     */
    Long create(CreateNewsRequestDto request, MultipartFile image);
}
