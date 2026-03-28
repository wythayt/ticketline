package ticketline.application.news;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.api.mapper.NewsMapper;
import ticketline.domain.model.News;
import ticketline.domain.model.NewsUserStatus;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.NewsUserStatusRepository;
import ticketline.infrastructure.storage.ImageStorage;

import java.io.IOException;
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
    private final ImageStorage imageStorage;
    private final NewsValidator newsValidator;

    public NewsServiceImpl(NewsRepository newsRepository,
                           NewsUserStatusRepository newsUserStatusRepository,
                           ImageStorage imageStorage,
                           NewsValidator newsValidator) {
        this.newsRepository = newsRepository;
        this.newsUserStatusRepository = newsUserStatusRepository;
        this.imageStorage = imageStorage;
        this.newsValidator = newsValidator;
    }

    /**
     * Returns public news list (no user-specific read/unread status).
     * Sorted by publication date descending.
     *
     * @return list of public news summaries sorted by publication date
     */
    @Override
    @Transactional(readOnly = true)
    public List<NewsSummaryDto> findPublic() {
        List<News> all = newsRepository.findAllByOrderByPublicationDateDesc();
        return all.stream()
            .map(news -> NewsMapper.toSummaryDto(news, false))
            .toList();
    }

    /**
     * Returns a paginated public news list (no user-specific read/unread status).
     * Sorted by publication date descending.
     *
     * @param pageable pagination and sorting information
     * @return page of public news summaries
     */
    @Override
    @Transactional(readOnly = true)
    public Page<NewsSummaryDto> findPublic(Pageable pageable) {
        Page<News> page = newsRepository.findAllByOrderByPublicationDateDesc(pageable);
        return page.map(news -> NewsMapper.toSummaryDto(news, false));
    }

    /**
     * Returns unread news for the given user (no entry in NewsUserStatus).
     *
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
     * Returns a paginated list of unread news for the given user.
     *
     * @param userEmail authenticated user email
     * @param pageable  pagination and sorting information
     * @return page of unread news summaries
     */
    @Override
    @Transactional(readOnly = true)
    public Page<NewsSummaryDto> findUnreadByUser(String userEmail, Pageable pageable) {
        Page<News> unreadPage = newsRepository.findUnreadForUser(userEmail, pageable);
        return unreadPage.map(news -> NewsMapper.toSummaryDto(news, false)); // unread = false
    }

    /**
     * Returns read news for the given user (entry exists in NewsUserStatus).
     *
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
     * Returns a paginated list of read news for the given user.
     *
     * @param userEmail authenticated user email
     * @param pageable  pagination and sorting information
     * @return page of read news summaries
     */
    @Override
    @Transactional(readOnly = true)
    public Page<NewsSummaryDto> findReadByUser(String userEmail, Pageable pageable) {
        Page<News> readPage = newsRepository.findReadForUser(userEmail, pageable);
        return readPage.map(news -> NewsMapper.toSummaryDto(news, true)); // read = true
    }

    /**
     * Returns detail view and marks the news as read for the user.
     *
     * @param newsId    news identifier
     * @param userEmail authenticated user email
     * @return detailed DTO or {@code null} if not found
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

        // detail for authenticated user: read = true
        return NewsMapper.toDetailDto(news, true);
    }

    /**
     * Returns public detail view for guests.
     * No read-status changes, no user-specific logic.
     *
     * @param newsId news identifier
     * @return detailed DTO or {@code null} if not found
     */
    @Override
    @Transactional(readOnly = true)
    public NewsDetailDto findPublicDetail(Long newsId) {
        Optional<News> optionalNews = newsRepository.findById(newsId);
        if (optionalNews.isEmpty()) {
            return null;
        }

        News news = optionalNews.get();
        // public detail: we do not track read status, so pass "false"
        return NewsMapper.toDetailDto(news, false);
    }

    /**
     * Creates a new news entry.
     *
     * @param request request payload
     * @return id of created item (placeholder)
     */
    @Override
    public Long create(CreateNewsRequestDto request, MultipartFile image) {
        newsValidator.validateNews(request, image);

        String relativeImagePath;
        try {
            relativeImagePath = imageStorage.saveNewsImage(
                image.getOriginalFilename(),
                image.getBytes(),
                image.getContentType()
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded image", e);
        }
        News news = NewsMapper.toNews(request, relativeImagePath);
        News saved = newsRepository.save(news);
        return saved.getId();
    }

    /**
     * Marks a news item as read for a given user.
     *
     * @param newsId    news identifier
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
