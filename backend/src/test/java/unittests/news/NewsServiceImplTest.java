package unittests.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.admin.CreateNewsRequestDto;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;

import ticketline.application.news.NewsServiceImpl;
import ticketline.application.news.NewsValidator;
import ticketline.domain.model.News;
import ticketline.domain.model.NewsUserStatus;
import ticketline.domain.repository.NewsRepository;
import ticketline.domain.repository.NewsUserStatusRepository;
import ticketline.infrastructure.exception.unchecked.ValidationException;
import ticketline.infrastructure.storage.ImageStorage;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class NewsServiceImplTest {

    private NewsRepository newsRepository;
    private NewsUserStatusRepository statusRepository;
    private NewsValidator newsValidator;
    private ImageStorage imageStorage;
    private NewsServiceImpl newsService;

    @BeforeEach
    void setUp() {
        newsRepository = mock(NewsRepository.class);
        statusRepository = mock(NewsUserStatusRepository.class);
        newsValidator = mock(NewsValidator.class);
        imageStorage = mock(ImageStorage.class);
        newsService = new NewsServiceImpl(newsRepository, statusRepository, imageStorage, newsValidator);
    }

    private News buildNews(Long id) {
        News news = mock(News.class);
        when(news.getId()).thenReturn(id);
        when(news.getTitle()).thenReturn("Title " + id);
        when(news.getImageUrl()).thenReturn("http://image/" + id);
        when(news.getPublicationDate()).thenReturn(OffsetDateTime.parse("2025-01-01T10:00:00Z"));
        when(news.getSummary()).thenReturn("Summary " + id);
        when(news.getFullText()).thenReturn("Full text " + id);
        return news;
    }

    @Test
    void findPublic_returnsSummariesWithReadFalse() {
        News n1 = buildNews(1L);
        News n2 = buildNews(2L);

        when(newsRepository.findAllByOrderByPublicationDateDesc())
            .thenReturn(List.of(n1, n2));

        List<NewsSummaryDto> result = newsService.findPublic();

        assertThat(result).hasSize(2);
        assertThat(result)
            .extracting(NewsSummaryDto::id)
            .containsExactly(1L, 2L);
        assertThat(result)
            .extracting(NewsSummaryDto::read)
            .containsOnly(false);

        verify(newsRepository).findAllByOrderByPublicationDateDesc();
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findUnreadByUser_returnsSummariesWithReadFalse() {
        String email = "user@test.com";
        News n1 = buildNews(1L);
        News n2 = buildNews(2L);

        when(newsRepository.findUnreadForUser(email)).thenReturn(List.of(n1, n2));

        List<NewsSummaryDto> result = newsService.findUnreadByUser(email);

        assertThat(result).hasSize(2);
        assertThat(result)
            .extracting(NewsSummaryDto::id)
            .containsExactly(1L, 2L);
        assertThat(result)
            .extracting(NewsSummaryDto::read)
            .containsOnly(false);

        verify(newsRepository).findUnreadForUser(email);
        verifyNoMoreInteractions(newsRepository);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findReadByUser_returnsSummariesWithReadTrue() {
        String email = "user@test.com";
        News n1 = buildNews(1L);

        when(newsRepository.findReadForUser(email)).thenReturn(List.of(n1));

        List<NewsSummaryDto> result = newsService.findReadByUser(email);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).read()).isTrue();
        verify(newsRepository).findReadForUser(email);
        verifyNoMoreInteractions(newsRepository);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findDetail_whenNoStatus_createsNewStatusAndReturnsDetailDto() {
        String email = "user@test.com";
        Long newsId = 10L;
        News news = buildNews(newsId);

        when(newsRepository.findById(newsId)).thenReturn(Optional.of(news));
        when(statusRepository.findByNewsIdAndUserEmail(newsId, email))
            .thenReturn(Optional.empty());

        NewsDetailDto detail = newsService.findDetail(newsId, email);

        assertThat(detail).isNotNull();
        assertThat(detail.id()).isEqualTo(newsId);
        assertThat(detail.read()).isTrue();

        ArgumentCaptor<NewsUserStatus> captor = ArgumentCaptor.forClass(NewsUserStatus.class);
        verify(statusRepository).save(captor.capture());

        NewsUserStatus saved = captor.getValue();
        assertThat(saved.getNewsId()).isEqualTo(newsId);
        assertThat(saved.getUserEmail()).isEqualTo(email);
        assertThat(saved.getReadAt()).isNotNull();
    }

    @Test
    void findDetail_whenExistingStatusWithoutReadAt_setsReadAtButDoesNotSaveNewEntity() {
        String email = "user@test.com";
        Long newsId = 11L;
        News news = buildNews(newsId);

        NewsUserStatus existingStatus = mock(NewsUserStatus.class);
        when(existingStatus.getReadAt()).thenReturn(null);

        when(newsRepository.findById(newsId)).thenReturn(Optional.of(news));
        when(statusRepository.findByNewsIdAndUserEmail(newsId, email))
            .thenReturn(Optional.of(existingStatus));

        NewsDetailDto detail = newsService.findDetail(newsId, email);

        assertThat(detail).isNotNull();
        assertThat(detail.id()).isEqualTo(newsId);
        assertThat(detail.read()).isTrue();

        // existing status should be updated, but repository.save() must NOT be called
        verify(existingStatus).setReadAt(any(OffsetDateTime.class));
        verify(statusRepository, never()).save(any());
    }

    @Test
    void findDetail_whenExistingStatusAlreadyHasReadAt_doesNotTouchStatus() {
        String email = "user@test.com";
        Long newsId = 12L;
        News news = buildNews(newsId);

        NewsUserStatus existingStatus = mock(NewsUserStatus.class);
        when(existingStatus.getReadAt()).thenReturn(OffsetDateTime.parse("2025-01-01T12:00:00Z"));

        when(newsRepository.findById(newsId)).thenReturn(Optional.of(news));
        when(statusRepository.findByNewsIdAndUserEmail(newsId, email))
            .thenReturn(Optional.of(existingStatus));

        NewsDetailDto detail = newsService.findDetail(newsId, email);

        assertThat(detail).isNotNull();
        assertThat(detail.id()).isEqualTo(newsId);
        assertThat(detail.read()).isTrue();

        // readAt is already set, so we must not update or save it
        verify(existingStatus, never()).setReadAt(any());
        verify(statusRepository, never()).save(any());
    }

    @Test
    void findDetail_returnsNullWhenNewsNotFound() {
        when(newsRepository.findById(999L)).thenReturn(Optional.empty());

        NewsDetailDto detail = newsService.findDetail(999L, "user@test.com");

        assertThat(detail).isNull();
        verify(newsRepository).findById(999L);
        verifyNoMoreInteractions(newsRepository);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void create_returnsId_andSavesNews_whenValid() throws Exception {
        // given
        CreateNewsRequestDto req = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image",
            "pic.png",
            "image/png",
            "fakepng".getBytes()
        );

        // validator: no exception
        doNothing().when(newsValidator).validateNews(req, image);

        // imageStorage returns relative path
        when(imageStorage.saveNewsImage(eq("pic.png"), any(byte[].class), eq("image/png")))
            .thenReturn("news/uuid.png");

        News savedNews = mock(News.class);
        when(savedNews.getId()).thenReturn(118L);
        when(newsRepository.save(any(News.class))).thenReturn(savedNews);

        // when
        Long id = newsService.create(req, image);

        // then
        assertThat(id).isEqualTo(118L);

        verify(newsValidator).validateNews(req, image);
        verify(imageStorage).saveNewsImage(eq("pic.png"), any(byte[].class), eq("image/png"));
        verify(newsRepository).save(any(News.class));
        verifyNoMoreInteractions(newsRepository, newsValidator, imageStorage);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void create_doesNotStoreAnything_whenValidationFails() {
        // given
        CreateNewsRequestDto req = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image", "pic.jpg", "image/jpeg", "fakejpg".getBytes()
        );

        ValidationException vex = new ValidationException("invalid");
        doThrow(vex).when(newsValidator).validateNews(req, image);

        // when / then
        assertThatThrownBy(() -> newsService.create(req, image))
            .isSameAs(vex);

        verify(newsValidator).validateNews(req, image);

        verifyNoInteractions(imageStorage);
        verifyNoInteractions(newsRepository);
        verifyNoInteractions(statusRepository);
    }
}
