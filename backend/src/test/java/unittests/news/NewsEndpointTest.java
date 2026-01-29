package unittests.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;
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
    void getPublicNews_returnsOkAndDelegatesWithPageable() {
        // given
        List<NewsSummaryDto> items = List.of(mock(NewsSummaryDto.class), mock(NewsSummaryDto.class));
        Page<NewsSummaryDto> pageResult = new PageImpl<>(items);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(newsService.findPublic(pageableCaptor.capture())).thenReturn(pageResult);

        // when
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPublicNews(1, 5);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(pageResult);

        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(1);
        assertThat(used.getPageSize()).isEqualTo(5);

        Sort.Order order = used.getSort().getOrderFor("publicationDate");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);

        verify(newsService).findPublic(any(Pageable.class));
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);
    }

    @Test
    void getPublicNews_normalizesInvalidPageAndSize() {
        // given
        Page<NewsSummaryDto> empty = Page.empty();
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(newsService.findPublic(pageableCaptor.capture())).thenReturn(empty);

        // when
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPublicNews(-10, 0);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(empty);

        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(0);
        assertThat(used.getPageSize()).isEqualTo(5); // DEFAULT_PAGE_SIZE in endpoint

        verify(newsService).findPublic(any(Pageable.class));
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

    @Test
    void getCurrent_delegatesToServiceWithUserEmailAndPageable() {
        // given
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        Page<NewsSummaryDto> pageResult = new PageImpl<>(List.of(mock(NewsSummaryDto.class)));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(newsService.findUnreadByUser(eq("john@example.com"), pageableCaptor.capture()))
            .thenReturn(pageResult);

        // when
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getCurrent(2, 7);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(pageResult);

        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(2);
        assertThat(used.getPageSize()).isEqualTo(7);

        Sort.Order order = used.getSort().getOrderFor("publicationDate");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);

        verify(currentUserProvider).get();
        verify(newsService).findUnreadByUser(eq("john@example.com"), any(Pageable.class));
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void getPast_delegatesToServiceWithUserEmailAndPageable() {
        // given
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        Page<NewsSummaryDto> pageResult = new PageImpl<>(List.of(mock(NewsSummaryDto.class)));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(newsService.findReadByUser(eq("john@example.com"), pageableCaptor.capture()))
            .thenReturn(pageResult);

        // when
        ResponseEntity<Page<NewsSummaryDto>> response = endpoint.getPast(1, 2);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(pageResult);

        Pageable used = pageableCaptor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(1);
        assertThat(used.getPageSize()).isEqualTo(2);

        Sort.Order order = used.getSort().getOrderFor("publicationDate");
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
