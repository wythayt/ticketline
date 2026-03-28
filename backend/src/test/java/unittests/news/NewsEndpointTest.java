package unittests.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.api.endpoint.NewsEndpoint;
import ticketline.application.news.NewsService;
import ticketline.application.security.AuthenticatedUser;
import ticketline.application.security.CurrentUserProvider;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NewsEndpointTest {

    private NewsService newsService;
    private CurrentUserProvider currentUserProvider;
    private NewsEndpoint endpoint;

    @BeforeEach
    void setUp() {
        newsService = mock(NewsService.class);
        currentUserProvider = mock(CurrentUserProvider.class);
        endpoint = new NewsEndpoint(newsService, currentUserProvider);
    }

    @Test
    void getPublicNews_returnsOkWithBodyFromService() {
        List<NewsSummaryDto> dtoList = List.of(); // we only care that it is passed through
        when(newsService.findPublic()).thenReturn(dtoList);

        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPublicNews(0, 50);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getContent()).isSameAs(dtoList);
        verify(newsService).findPublic();
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);
    }

    @Test
    void getPublicDetail_returnsOkWhenNewsExists() {
        Long id = 10L;
        NewsDetailDto detailDto = mock(NewsDetailDto.class);
        when(newsService.findPublicDetail(id)).thenReturn(detailDto);

        ResponseEntity<NewsDetailDto> response = endpoint.getPublicDetail(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(detailDto);
        verify(newsService).findPublicDetail(id);
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);
    }

    @Test
    void getPublicDetail_returnsNotFoundWhenNewsMissing() {
        Long id = 999L;
        when(newsService.findPublicDetail(id)).thenReturn(null);

        ResponseEntity<NewsDetailDto> response = endpoint.getPublicDetail(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
        verify(newsService).findPublicDetail(id);
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);
    }

    /**
     * Verifies that /news/current:
     * - uses the current user from CurrentUserProvider
     * - performs in-memory pagination on the list from the service
     * - wraps the result in a Page with correct page metadata.
     */
    @Test
    void getCurrent_paginatesInMemoryAndReturnsPageForCurrentUser() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        // three unread items in total
        NewsSummaryDto n1 = mock(NewsSummaryDto.class);
        NewsSummaryDto n2 = mock(NewsSummaryDto.class);
        NewsSummaryDto n3 = mock(NewsSummaryDto.class);
        List<NewsSummaryDto> allUnread = List.of(n1, n2, n3);

        when(newsService.findUnreadByUser("john@example.com")).thenReturn(allUnread);

        // request page 1 with size 1 -> should return the second element only
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getCurrent(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Page<NewsSummaryDto> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getContent()).hasSize(1);
        assertThat(body.getContent().get(0)).isSameAs(n2);

        // Page metadata should reflect total elements and page parameters
        assertThat(body.getTotalElements()).isEqualTo(3);
        assertThat(body.getNumber()).isEqualTo(1);
        assertThat(body.getSize()).isEqualTo(1);

        verify(currentUserProvider).get();
        verify(newsService).findUnreadByUser("john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    /**
     * Verifies that /news/current returns an empty Page (with correct totalElements)
     * if the requested page is out of range for the number of unread items.
     */
    @Test
    void getCurrent_returnsEmptyPageWhenPageOutOfRange() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        // only two unread items
        List<NewsSummaryDto> allUnread = List.of(
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class)
        );
        when(newsService.findUnreadByUser("john@example.com")).thenReturn(allUnread);

        // request page too large -> endpoint should return an empty page
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getCurrent(10, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Page<NewsSummaryDto> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getContent()).isEmpty();
        // totalElements still reflects all unread items
        assertThat(body.getTotalElements()).isEqualTo(2);

        verify(currentUserProvider).get();
        verify(newsService).findUnreadByUser("john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    /**
     * Verifies that /news/past:
     * - uses the current user from CurrentUserProvider
     * - delegates to NewsService with a Pageable instance
     * - returns the Page returned by the service.
     */
    @Test
    void getPast_usesCurrentUserAndDelegatesToServiceWithPageable() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        // Prepare a page with three items
        List<NewsSummaryDto> items = List.of(
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class)
        );
        Page<NewsSummaryDto> pageResult = new PageImpl<>(items);

        when(newsService.findReadByUser(eq("john@example.com"), any(Pageable.class)))
            .thenReturn(pageResult);

        // request page 1 with size 2
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPast(1, 2);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(pageResult);

        verify(currentUserProvider).get();
        verify(newsService).findReadByUser(eq("john@example.com"), any(Pageable.class));
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    /**
     * Verifies that getPast() normalizes invalid page/size parameters
     * (negative page, non-positive size) before building the Pageable.
     */
    @Test
    void getPast_normalizesInvalidPageAndSizeBeforeDelegating() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        Page<NewsSummaryDto> emptyPage = Page.empty();
        // We capture the Pageable to inspect how the endpoint constructed it.
        final var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(newsService.findReadByUser(eq("john@example.com"), pageableCaptor.capture()))
            .thenReturn(emptyPage);

        // pass invalid parameters: page < 0 and size <= 0
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPast(-5, 0);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(emptyPage);

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getPageNumber()).isEqualTo(0);
        assertThat(usedPageable.getPageSize()).isEqualTo(50); // default value in endpoint

        Sort sort = usedPageable.getSort();
        Sort.Order order = sort.getOrderFor("publicationDate");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);

        verify(currentUserProvider).get();
        verify(newsService).findReadByUser(eq("john@example.com"), any(Pageable.class));
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void getDetail_returnsOkAndMarksReadForCurrentUser() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        Long id = 5L;
        NewsDetailDto detailDto = mock(NewsDetailDto.class);
        when(newsService.findDetail(id, "john@example.com")).thenReturn(detailDto);

        ResponseEntity<NewsDetailDto> response = endpoint.getDetail(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(detailDto);
        verify(currentUserProvider).get();
        verify(newsService).findDetail(id, "john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void getDetail_returnsNotFoundWhenNewsMissing() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        Long id = 999L;
        when(newsService.findDetail(id, "john@example.com")).thenReturn(null);

        ResponseEntity<NewsDetailDto> response = endpoint.getDetail(id);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
        verify(currentUserProvider).get();
        verify(newsService).findDetail(id, "john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void create_returnsCreatedAndDelegatesToService() {
        CreateNewsRequestDto dto = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image",
            "pic.png",
            "image/png",
            "fakepng".getBytes()
        );

        long createdId = 118L;
        when(newsService.create(dto, image)).thenReturn(createdId);

        ResponseEntity<?> response = endpoint.create(dto, image);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();

        verify(newsService).create(dto, image);
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);
    }
}
