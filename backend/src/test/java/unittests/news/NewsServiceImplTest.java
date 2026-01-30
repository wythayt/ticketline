package unittests.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;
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

import static org.assertj.core.api.Assertions.*;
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
    void findPublic_returnsPageSummariesWithReadFalse() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "publicationDate"));

        News n1 = buildNews(1L);
        News n2 = buildNews(2L);

        Page<News> repoPage = new PageImpl<>(List.of(n1, n2), pageable, 2);
        when(newsRepository.findAllByOrderByPublicationDateDesc(pageable)).thenReturn(repoPage);

        Page<NewsSummaryDto> result = newsService.findPublic(pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(NewsSummaryDto::id).containsExactly(1L, 2L);
        assertThat(result.getContent()).extracting(NewsSummaryDto::read).containsOnly(false);

        verify(newsRepository).findAllByOrderByPublicationDateDesc(pageable);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findUnreadByUser_returnsPageSummariesWithReadFalse() {
        String email = "user@test.com";
        Pageable pageable = PageRequest.of(1, 5);

        News n1 = buildNews(1L);
        News n2 = buildNews(2L);

        when(newsRepository.findUnreadForUser(email, pageable))
            .thenReturn(new PageImpl<>(List.of(n1, n2), pageable, 10));

        Page<NewsSummaryDto> result = newsService.findUnreadByUser(email, pageable);

        assertThat(result.getTotalElements()).isEqualTo(10);
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getSize()).isEqualTo(5);
        assertThat(result.getContent()).extracting(NewsSummaryDto::read).containsOnly(false);

        verify(newsRepository).findUnreadForUser(email, pageable);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findReadByUser_returnsPageSummariesWithReadTrue() {
        String email = "user@test.com";
        Pageable pageable = PageRequest.of(0, 5);

        News n1 = buildNews(1L);

        when(newsRepository.findReadForUser(email, pageable))
            .thenReturn(new PageImpl<>(List.of(n1), pageable, 1));

        Page<NewsSummaryDto> result = newsService.findReadByUser(email, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).read()).isTrue();

        verify(newsRepository).findReadForUser(email, pageable);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findPublicDetail_returnsNullWhenNewsNotFound() {
        when(newsRepository.findById(999L)).thenReturn(Optional.empty());

        NewsDetailDto detail = newsService.findPublicDetail(999L);

        assertThat(detail).isNull();
        verify(newsRepository).findById(999L);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findPublicDetail_returnsDetailWithReadFalse() {
        Long newsId = 10L;
        News news = buildNews(newsId);

        when(newsRepository.findById(newsId)).thenReturn(Optional.of(news));

        NewsDetailDto detail = newsService.findPublicDetail(newsId);

        assertThat(detail).isNotNull();
        assertThat(detail.id()).isEqualTo(newsId);
        assertThat(detail.read()).isFalse();

        verify(newsRepository).findById(newsId);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void findDetail_whenNoStatus_createsNewStatusAndReturnsDetailDto() {
        String email = "user@test.com";
        Long newsId = 10L;
        News news = buildNews(newsId);

        when(newsRepository.findById(newsId)).thenReturn(Optional.of(news));
        when(statusRepository.findByNewsIdAndUserEmail(newsId, email)).thenReturn(Optional.empty());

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
    void findDetail_whenExistingStatusWithoutReadAt_setsReadAtAndSaves() {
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

        verify(existingStatus).setReadAt(any(OffsetDateTime.class));
        verify(statusRepository).save(existingStatus);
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

        verify(existingStatus, never()).setReadAt(any());
        verify(statusRepository, never()).save(any());
    }

    @Test
    void findDetail_returnsNullWhenNewsNotFound() {
        when(newsRepository.findById(999L)).thenReturn(Optional.empty());

        NewsDetailDto detail = newsService.findDetail(999L, "user@test.com");

        assertThat(detail).isNull();
        verify(newsRepository).findById(999L);
        verifyNoInteractions(statusRepository);
    }

    @Test
    void create_returnsId_andSavesNews_whenValid() throws Exception {
        CreateNewsRequestDto req = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image",
            "pic.png",
            "image/png",
            "fakepng".getBytes()
        );

        doNothing().when(newsValidator).validateNews(req, image);

        when(imageStorage.saveNewsImage(eq("pic.png"), any(byte[].class), eq("image/png")))
            .thenReturn("news/uuid.png");

        News savedNews = mock(News.class);
        when(savedNews.getId()).thenReturn(118L);
        when(newsRepository.save(any(News.class))).thenReturn(savedNews);

        Long id = newsService.create(req, image);

        assertThat(id).isEqualTo(118L);

        verify(newsValidator).validateNews(req, image);
        verify(imageStorage).saveNewsImage(eq("pic.png"), any(byte[].class), eq("image/png"));
        verify(newsRepository).save(any(News.class));
        verifyNoInteractions(statusRepository);
    }

    @Test
    void create_doesNotStoreAnything_whenValidationFails() {
        CreateNewsRequestDto req = new CreateNewsRequestDto("Title", "Summary", "Full text");
        MultipartFile image = new MockMultipartFile(
            "image", "pic.jpg", "image/jpeg", "fakejpg".getBytes()
        );

        ValidationException vex = new ValidationException("invalid");
        doThrow(vex).when(newsValidator).validateNews(req, image);

        assertThatThrownBy(() -> newsService.create(req, image)).isSameAs(vex);

        verify(newsValidator).validateNews(req, image);
        verifyNoInteractions(imageStorage);
        verifyNoInteractions(newsRepository);
        verifyNoInteractions(statusRepository);
    }
}
