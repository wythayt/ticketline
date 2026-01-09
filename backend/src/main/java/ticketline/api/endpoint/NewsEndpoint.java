package ticketline.api.endpoint;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.news.CreateNewsRequest;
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
     * Returns read (past) news for the authenticated user.
     * @return list of read news summaries
     */
    @GetMapping("/news/past")
    public ResponseEntity<List<NewsSummaryDto>> getPast() {
        AuthenticatedUser user = currentUserProvider.get();
        List<NewsSummaryDto> result = newsService.findReadByUser(user.getEmail());
        return ResponseEntity.ok(result);
    }

    /**
     * Returns detail information for a single news item.
     * @param id news identifier
     * @return detailed news DTO or 404 if not found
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
     * @param request creation payload
     * @return created news id
     */
    @PostMapping("/admin/news")
    public ResponseEntity<?> create(@RequestBody CreateNewsRequest request) {
        Long createdId = newsService.create(request);
        // small inline response object with the id field
        record IdResponse(Long id) {}
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new IdResponse(createdId));
    }
}
