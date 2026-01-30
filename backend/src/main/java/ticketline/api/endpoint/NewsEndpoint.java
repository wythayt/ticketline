package ticketline.api.endpoint;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.application.news.NewsService;
import ticketline.application.security.AuthenticatedUser;
import ticketline.application.security.CurrentUserProvider;

/**
 * REST endpoint for news operations.
 */
@RestController
@RequestMapping("/api")
public class NewsEndpoint {

    private static final int DEFAULT_PAGE_SIZE = 5;
    private static final int MAX_PAGE_SIZE = 200;

    private final NewsService newsService;
    private final CurrentUserProvider currentUserProvider;

    public NewsEndpoint(NewsService newsService, CurrentUserProvider currentUserProvider) {
        this.newsService = newsService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * Public list of news (no user-specific read/unread).
     * Accessible without authentication.
     * <p>
     * Supports pagination via "page" and "size" query parameters.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 5)
     * @return page of public news summaries
     */
    @GetMapping("/news")
    public ResponseEntity<Page<NewsSummaryDto>> getPublicNews(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        int safePage = sanitizePage(page);
        int safeSize = sanitizeSize(size, DEFAULT_PAGE_SIZE);

        PageRequest pageable = PageRequest.of(
            safePage,
            safeSize,
            Sort.by(Sort.Direction.DESC, "publicationDate")
        );

        Page<NewsSummaryDto> result = newsService.findPublic(pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Public detail of a single news item (for guests).
     * Does NOT depend on current user or read-status.
     *
     * @param id news identifier
     * @return news detail or 404 if not found
     */
    @GetMapping("/news/public/{id}")
    public ResponseEntity<NewsDetailDto> getPublicDetail(@PathVariable("id") Long id) {
        NewsDetailDto detail = newsService.findPublicDetail(id);

        if (detail == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(detail);
    }

    /**
     * Returns unread (current) news for the authenticated user.
     * <p>
     * Supports pagination via "page" and "size" query parameters.
     * Pagination is applied in the database.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 5)
     * @return page of unread news summaries for the requested page
     */
    @GetMapping("/news/current")
    public ResponseEntity<Page<NewsSummaryDto>> getCurrent(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        int safePage = sanitizePage(page);
        int safeSize = sanitizeSize(size, DEFAULT_PAGE_SIZE);

        AuthenticatedUser user = currentUserProvider.get();

        PageRequest pageable = PageRequest.of(
            safePage,
            safeSize,
            Sort.by(Sort.Direction.DESC, "publicationDate")
        );

        Page<NewsSummaryDto> result =
            newsService.findUnreadByUser(user.getEmail(), pageable);

        return ResponseEntity.ok(result);
    }



    /**
     * Returns read (archived) news for the authenticated user.
     * <p>
     * Supports pagination via "page" and "size" query parameters.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 5)
     * @return page of read news summaries for the given user
     */
    @GetMapping("/news/past")
    public ResponseEntity<Page<NewsSummaryDto>> getPast(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        int safePage = sanitizePage(page);
        int safeSize = sanitizeSize(size, DEFAULT_PAGE_SIZE);

        AuthenticatedUser user = currentUserProvider.get();

        PageRequest pageable = PageRequest.of(
            safePage,
            safeSize,
            Sort.by(Sort.Direction.DESC, "publicationDate")
        );

        Page<NewsSummaryDto> result = newsService.findReadByUser(user.getEmail(), pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Returns detail information for a single news item for authenticated user.
     * This version takes user-specific behaviour into account (marking as read).
     *
     * @param id news identifier
     * @return news detail or 404 if not found
     */
    @GetMapping("/news/{id}")
    public ResponseEntity<NewsDetailDto> getDetail(@PathVariable("id") Long id) {
        AuthenticatedUser user = currentUserProvider.get();
        NewsDetailDto detail = newsService.findDetail(id, user.getEmail());

        if (detail == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(detail);
    }

    /**
     * Creates a new news entry (admin only).
     *
     * @param dto creation payload
     * @return created news id
     */
    @PostMapping(path = "/admin/create-news",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> create(
        @RequestPart("dto") CreateNewsRequestDto dto,
        @RequestPart("image") MultipartFile image
    ) {
        Long createdId = newsService.create(dto, image);
        // small inline response object with the id field
        record IdResponse(Long id) {}
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new IdResponse(createdId));
    }

    private static int sanitizePage(int page) {
        return Math.max(page, 0);
    }

    private static int sanitizeSize(int size, int defaultSize) {
        if (size <= 0) {
            return defaultSize;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
