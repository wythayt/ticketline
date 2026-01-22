package unittests.news;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.api.endpoint.NewsEndpoint;
import ticketline.application.news.NewsService;
import ticketline.application.security.AuthenticatedUser;
import ticketline.application.security.CurrentUserProvider;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

        ResponseEntity<List<NewsSummaryDto>> response = endpoint.getPublicNews();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dtoList);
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

    @Test
    void getCurrent_usesCurrentUserAndReturnsUnreadNews() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        List<NewsSummaryDto> dtoList = List.of();
        when(newsService.findUnreadByUser("john@example.com")).thenReturn(dtoList);

        ResponseEntity<List<NewsSummaryDto>> response = endpoint.getCurrent();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dtoList);
        verify(currentUserProvider).get();
        verify(newsService).findUnreadByUser("john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void getPast_paginatesInMemoryAndUsesCurrentUser() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        // three read items in total
        List<NewsSummaryDto> allRead = List.of(
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class)
        );
        when(newsService.findReadByUser("john@example.com")).thenReturn(allRead);

        // request page 1 with size 1 -> should return the second element only
        ResponseEntity<List<NewsSummaryDto>> response = endpoint.getPast(1, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0)).isSameAs(allRead.get(1));

        verify(currentUserProvider).get();
        verify(newsService).findReadByUser("john@example.com");
        verifyNoMoreInteractions(newsService, currentUserProvider);
    }

    @Test
    void getPast_returnsEmptyListWhenPageOutOfRange() {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getEmail()).thenReturn("john@example.com");
        when(currentUserProvider.get()).thenReturn(user);

        List<NewsSummaryDto> allRead = List.of(
            mock(NewsSummaryDto.class),
            mock(NewsSummaryDto.class)
        );
        when(newsService.findReadByUser("john@example.com")).thenReturn(allRead);

        // page too large
        ResponseEntity<List<NewsSummaryDto>> response = endpoint.getPast(10, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();

        verify(currentUserProvider).get();
        verify(newsService).findReadByUser("john@example.com");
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
    void create_returnsOkAndId_whenServiceCreatesNews() {
        // given
        CreateNewsRequestDto dto = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image",
            "pic.png",
            "image/png",
            "fakepng".getBytes()
        );

        long createdId = 118L;
        when(newsService.create(dto, image)).thenReturn(createdId);

        // when
        ResponseEntity<Long> response = endpoint.create(dto, image);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(createdId);

        verify(newsService).create(dto, image);
        verifyNoMoreInteractions(newsService);
        verifyNoInteractions(currentUserProvider);

    }

}
