package ticketline.application.news;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.news.CreateNewsRequest;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.api.mapper.NewsMapper;
import ticketline.domain.model.News;
import ticketline.domain.model.NewsUserStatus;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.NewsUserStatusRepository;


import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of NewsService using JPA repositories and read status tracking.
 */
@Service
@Transactional
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;
    private final NewsUserStatusRepository newsUserStatusRepository;

    public NewsServiceImpl(NewsRepository newsRepository,
                           NewsUserStatusRepository newsUserStatusRepository) {
        this.newsRepository = newsRepository;
        this.newsUserStatusRepository = newsUserStatusRepository;
    }

    /**
     * Returns unread news for the given user (no entry in NewsUserStatus).
     * @param userEmail authenticated user email
     * @return list of unread news summaries
     */
    @Override
    @Transactional(readOnly = true)
    public List<NewsSummaryDto> findUnreadByUser(String userEmail) {
        List<News> unread = newsRepository.findUnreadForUser(userEmail);
        return unread.stream()
            .map(news -> NewsMapper.toSummaryDto(news, false)) // unread = false
            .toList();
    }

    /**
     * Returns read news for the given user (entry exists in NewsUserStatus).
     * @param userEmail authenticated user email
     * @return list of read news summaries
     */
    @Override
    @Transactional(readOnly = true)
    public List<NewsSummaryDto> findReadByUser(String userEmail) {
        List<News> read = newsRepository.findReadForUser(userEmail);
        return read.stream()
            .map(news -> NewsMapper.toSummaryDto(news, true)) // read = true
            .toList();
    }

    /**
     * Returns detail view and marks the news as read for the user.
     * @param newsId news identifier
     * @param userEmail authenticated user email
     * @return detailed DTO or null if not found
     */
    @Override
    public NewsDetailDto findDetail(Long newsId, String userEmail) {
        Optional<News> optionalNews = newsRepository.findById(newsId);
        if (optionalNews.isEmpty()) {
            return null;
        }

        News news = optionalNews.get();

        // mark as read on detail view open
        markNewsAsRead(news.getId(), userEmail);

        // detail: read = true
        return NewsMapper.toDetailDto(news, true);
    }

    /**
     * Creates a new news entry.
     * Сейчас оставляем заглушку — реальную реализацию сделаем в admin-story.
     * @param request request payload
     * @return id of created item (placeholder)
     */
    @Override
    public Long create(CreateNewsRequest request) {
        // TODO: implement create logic in admin news story
        return 1L;
    }

    /**
     * Marks a news item as read for a given user.
     * @param newsId news identifier
     * @param userEmail authenticated user email
     */
    private void markNewsAsRead(Long newsId, String userEmail) {
        Optional<NewsUserStatus> existing =
            newsUserStatusRepository.findByNewsIdAndUserEmail(newsId, userEmail);

        if (existing.isPresent()) {
            NewsUserStatus status = existing.get();
            if (status.getReadAt() == null) {
                status.setReadAt(OffsetDateTime.now());
            }
        } else {
            NewsUserStatus status =
                new NewsUserStatus(newsId, userEmail, OffsetDateTime.now());
            newsUserStatusRepository.save(status);
        }
    }
}
