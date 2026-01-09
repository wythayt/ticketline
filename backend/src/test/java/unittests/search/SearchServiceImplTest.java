package unittests.search;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.api.dto.search.PerformanceResultDto;
import ticketline.api.mapper.EventMapper;
import ticketline.api.mapper.SearchMapper;
import ticketline.application.impl.SearchServiceImpl;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SearchServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private PerformanceRepository performanceRepository;

    @Mock
    private SeatmapSeatJpaRepository seatmapSeatRepository;

    @Mock
    private SeatmapSectorJpaRepository seatmapSectorRepository;

    @InjectMocks
    private SearchServiceImpl searchService;

    @Mock
    private EventMapper eventMapper;

    @Mock
    private SearchMapper searchMapper;

    @Test
    void filterEventsByCategory_returnsOnlyMatchingEvents() {
        Event e1 = new Event();
        e1.setEventId(1L);
        e1.setCategory(EventCategory.CONCERT);

        when(eventRepository.findByCategory(EventCategory.CONCERT))
            .thenReturn(List.of(e1));

        EventDto dto1 = new EventDto(1L, "t", "d", "img", 90, "org");
        when(eventMapper.eventToDto(e1)).thenReturn(dto1);

        // when
        List<EventDto> result = searchService.filterEventsByCategory(EventCategory.CONCERT);

        // then
        assertEquals(1, result.size());
        assertSame(dto1, result.get(0));

        verify(eventRepository).findByCategory(EventCategory.CONCERT);
        verify(eventMapper).eventToDto(e1);
        verifyNoMoreInteractions(eventRepository, eventMapper);
    }

    @Test
    void filterEventsByCategory_nullCategory_returnsAllEvents() {
        // given
        Event e1 = new Event(); e1.setEventId(1L);
        Event e2 = new Event(); e2.setEventId(2L);

        when(eventRepository.findAll()).thenReturn(List.of(e1, e2));

        EventDto dto1 = new EventDto(1L, "t1", "d1", "img1", 90, "org1");
        EventDto dto2 = new EventDto(2L, "t2", "d2", "img2", 60, "org2");

        when(eventMapper.eventToDto(e1)).thenReturn(dto1);
        when(eventMapper.eventToDto(e2)).thenReturn(dto2);

        // when
        List<EventDto> result = searchService.filterEventsByCategory(null);

        // then
        assertEquals(2, result.size());
        assertSame(dto1, result.get(0));
        assertSame(dto2, result.get(1));

        verify(eventRepository).findAll();
        verify(eventMapper).eventToDto(e1);
        verify(eventMapper).eventToDto(e2);
    }

    @Test
    void filterEventsByCategory_noMatchingEvents_returnsEmptyList() {
        // given
        when(eventRepository.findByCategory(EventCategory.SPORTS))
            .thenReturn(List.of());

        // when
        List<EventDto> result = searchService.filterEventsByCategory(EventCategory.SPORTS);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(eventRepository).findByCategory(EventCategory.SPORTS);
        verifyNoInteractions(eventMapper);
    }

    @Test
    void getPerformancesByEvent_returnsMappedPerformances() {
        // given
        Long eventId = 10L;

        Performance p1 = new Performance();
        p1.setPerformanceId(1L);

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);

        when(performanceRepository.findByEvent_EventId(eventId))
            .thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, null, null, "Vienna", "Venue A");
        PerformanceDto pd2 = new PerformanceDto(2L, null, null, "Vienna", "Venue B");

        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);
        when(eventMapper.performanceToDto(p2)).thenReturn(pd2);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);
        rd1.setCity("Vienna");
        rd1.setVenue("Venue A");

        PerformanceResultDto rd2 = new PerformanceResultDto();
        rd2.setPerformanceId(2L);
        rd2.setCity("Vienna");
        rd2.setVenue("Venue B");

        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);
        when(searchMapper.performanceDtoToResultDto(pd2)).thenReturn(rd2);

        // when
        List<PerformanceResultDto> result = searchService.getPerformancesByEvent(eventId);

        // then
        assertEquals(2, result.size());
        assertSame(rd1, result.get(0));
        assertSame(rd2, result.get(1));

        verify(performanceRepository).findByEvent_EventId(eventId);
        verify(eventMapper).performanceToDto(p1);
        verify(eventMapper).performanceToDto(p2);
        verify(searchMapper).performanceDtoToResultDto(pd1);
        verify(searchMapper).performanceDtoToResultDto(pd2);
    }


    @Test
    void getPerformancesByEvent_noPerformances_returnsEmptyList() {
        // given
        Long eventId = 99L;

        when(performanceRepository.findByEvent_EventId(eventId))
            .thenReturn(List.of());

        // when
        List<PerformanceResultDto> result =
            searchService.getPerformancesByEvent(eventId);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(performanceRepository).findByEvent_EventId(eventId);
        verifyNoInteractions(eventMapper);
        verifyNoInteractions(searchMapper);
    }


    @Test
    void getPerformancesByEvent_nullEventId_throwsIllegalArgumentException() {
        // when / then
        assertThrows(IllegalArgumentException.class,
                     () -> searchService.getPerformancesByEvent(null));

        verifyNoInteractions(performanceRepository);
        verifyNoInteractions(eventMapper);
        verifyNoInteractions(searchMapper);
    }

}
