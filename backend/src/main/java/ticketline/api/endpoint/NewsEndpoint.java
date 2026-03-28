package ticketline.api.endpoint;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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
import ticketline.application.security.AuthenticatedUser;
import ticketline.application.security.CurrentUserProvider;
import ticketline.application.news.NewsService;

import java.util.List;

/**
 * REST endpoint for news operations.
 */
@RestController
@RequestMapping("/api")
public class NewsEndpoint {

    private final NewsService newsService;
    private final CurrentUserProvider currentUserProvider;

    public NewsEndpoint(NewsService newsService, CurrentUserProvider currentUserProvider) {
        this.newsService = newsService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * Public list of news (no user-specific read/unread).
     * Accessible without authentication.
     *
     * @return list of public news summaries
     */
    @GetMapping("/news")
    public ResponseEntity<Page<NewsSummaryDto>> getPublicNews(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size
    ) {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 50;
        }
        List<NewsSummaryDto> all = newsService.findPublic();
        int fromIndex = page * size;
        if (fromIndex >= all.size()) {
            PageRequest pageable = PageRequest.of(page, size);
            Page<NewsSummaryDto> emptyPage =
                new PageImpl<>(List.of(), pageable, all.size());
            return ResponseEntity.ok(emptyPage);
        }
        int toIndex = Math.min(fromIndex + size, all.size());
        List<NewsSummaryDto> slice = all.subList(fromIndex, toIndex);
        PageRequest pageable = PageRequest.of(page, size);
        Page<NewsSummaryDto> result = new PageImpl<>(slice, pageable, all.size());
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
     * Pagination is applied in-memory on the list returned by the service.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 50)
     * @return page of unread news summaries for the requested page
     */
    @GetMapping("/news/current")
    public ResponseEntity<Page<NewsSummaryDto>> getCurrent(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size) {

        // basic defensive checks
        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 50;
        }

        AuthenticatedUser user = currentUserProvider.get();
        List<NewsSummaryDto> allUnread = newsService.findUnreadByUser(user.getEmail());

        int fromIndex = page * size;
        if (fromIndex >= allUnread.size()) {
            // requested page is out of range -> return empty page
            PageRequest pageable = PageRequest.of(page, size);
            Page<NewsSummaryDto> emptyPage =
                new PageImpl<>(List.of(), pageable, allUnread.size());
            return ResponseEntity.ok(emptyPage);
        }

        int toIndex = Math.min(fromIndex + size, allUnread.size());
        List<NewsSummaryDto> slice = allUnread.subList(fromIndex, toIndex);

        PageRequest pageable = PageRequest.of(page, size);
        Page<NewsSummaryDto> result =
            new PageImpl<>(slice, pageable, allUnread.size());

        return ResponseEntity.ok(result);
    }

    /**
     * Returns read (archived) news for the authenticated user.
     * <p>
     * Supports pagination via "page" and "size" query parameters.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 50)
     * @return page of read news summaries for the given user
     */
    @GetMapping("/news/past")
    public ResponseEntity<Page<NewsSummaryDto>> getPast(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size) {

        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 50;
        }

        AuthenticatedUser user = currentUserProvider.get();

        PageRequest pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "publicationDate")
        );

        Page<NewsSummaryDto> result = newsService.findReadByUser(user.getEmail(), pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Returns detail information for a single news item for authenticated user.
     * This version may take user-specific behaviour into account (e.g. marking as read).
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
}
