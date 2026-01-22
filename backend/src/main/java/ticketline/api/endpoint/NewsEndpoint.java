package ticketline.api.endpoint;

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
     */
    @GetMapping("/news")
    public ResponseEntity<List<NewsSummaryDto>> getPublicNews() {
        List<NewsSummaryDto> result = newsService.findPublic();
        return ResponseEntity.ok(result);
    }

    /**
     * Public detail of a single news item (for guests).
     * Does NOT depend on current user or read-status.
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
     * @return list of unread news summaries
     */
    @GetMapping("/news/current")
    public ResponseEntity<List<NewsSummaryDto>> getCurrent() {
        AuthenticatedUser user = currentUserProvider.get();
        List<NewsSummaryDto> result = newsService.findUnreadByUser(user.getEmail());
        return ResponseEntity.ok(result);
    }

    /**
     * Returns read (archived) news for the authenticated user.
     *
     * Supports optional pagination via "page" and "size" query parameters.
     *
     * @param page zero-based page index (optional, default 0)
     * @param size page size (optional, default 50)
     * @return list of read news summaries for the given page
     */
    @GetMapping("/news/past")
    public ResponseEntity<List<NewsSummaryDto>> getPast(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "50") int size) {

        AuthenticatedUser user = currentUserProvider.get();
        List<NewsSummaryDto> allRead = newsService.findReadByUser(user.getEmail());

        // simple in-memory pagination (sufficient for our use case)
        if (page < 0) page = 0;
        if (size <= 0) size = 50;

        int fromIndex = page * size;
        if (fromIndex >= allRead.size()) {
            return ResponseEntity.ok(List.of());
        }

        int toIndex = Math.min(fromIndex + size, allRead.size());
        List<NewsSummaryDto> slice = allRead.subList(fromIndex, toIndex);

        return ResponseEntity.ok(slice);
    }

    /**
     * Returns detail information for a single news item for authenticated user.
     * This version can учитывать пользователя (например, помечать как прочитанное).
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
     * @param dto creation payload
     * @return created news id
     */
    @PostMapping(path = "/admin/create-news",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Long> create(
        @RequestPart("dto") CreateNewsRequestDto dto,
        @RequestPart("image") MultipartFile image
    ) {
        Long createdId = newsService.create(dto, image);
        return ResponseEntity.ok(createdId);
    }
}
