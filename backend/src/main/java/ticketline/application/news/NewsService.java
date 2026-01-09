package ticketline.application.news;

import ticketline.api.dto.news.CreateNewsRequest;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;

import java.util.List;

/**
 * Service for managing news for users and admins.
 */
public interface NewsService {

    /**
     * Returns unread news for a given user.
     * @param userEmail authenticated user email
     * @return list of unread news summaries
     */
    List<NewsSummaryDto> findUnreadByUser(String userEmail);

    /**
     * Returns read (archived) news for a given user.
     * @param userEmail authenticated user email
     * @return list of read news summaries
     */
    List<NewsSummaryDto> findReadByUser(String userEmail);

    /**
     * Returns detail for a single news item.
     * @param newsId news identifier
     * @param userEmail authenticated user email
     * @return detailed news DTO or null if not found
     */
    NewsDetailDto findDetail(Long newsId, String userEmail);

    /**
     * Creates a new news entry.
     * @param request request payload
     * @return id of created news item
     */
    Long create(CreateNewsRequest request);
}
