package unittests.search;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.api.dto.search.*;
import ticketline.api.mapper.EventMapper;
import ticketline.api.mapper.SearchMapper;
import ticketline.application.impl.SearchServiceImpl;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.seatmap.VenueLayout;
import ticketline.domain.repository.*;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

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


    @Mock
    private SeatmapSeatJpaRepository seatmapSeatJpaRepository;

    @Mock
    private SeatmapSectorJpaRepository seatmapSectorJpaRepository;

    @Mock
    private SearchPricingRepository searchPricingRepository;

    @Test
    void filterEventsByCategory_returnsOnlyMatchingEvents() {
        Event e1 = new Event();
        e1.setEventId(1L);
        e1.setCategory(EventCategory.CONCERT);

        when(eventRepository.findByCategory(EventCategory.CONCERT))
            .thenReturn(List.of(e1));

        EventDto dto1 = new EventDto(1L, "t", "d", "img", 90L, "org", EventCategory.CONCERT);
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

        EventDto dto1 = new EventDto(1L, "t1", "d1", "img1", 90L, "org1", EventCategory.CONCERT);
        EventDto dto2 = new EventDto(2L, "t2", "d2", "img2", 60L, "org2", EventCategory.CONCERT);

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


    @Test
    void getEventsByOrganization_returnsMappedEvents() {
        // given
        String organization = "LiveNation";

        Event e1 = new Event();
        e1.setEventId(1L);

        Event e2 = new Event();
        e2.setEventId(2L);

        when(eventRepository.findByOrganizationNameIgnoreCase(organization))
            .thenReturn(List.of(e1, e2));

        EventDto d1 = new EventDto(1L, "t1", "d1", "img1", 90L, organization, EventCategory.CONCERT);
        EventDto d2 = new EventDto(2L, "t2", "d2", "img2", 60L, organization, EventCategory.CONCERT);

        when(eventMapper.eventToDto(e1)).thenReturn(d1);
        when(eventMapper.eventToDto(e2)).thenReturn(d2);

        // when
        List<EventDto> result = searchService.getEventsByOrganization(organization);

        // then
        assertEquals(2, result.size());
        assertSame(d1, result.get(0));
        assertSame(d2, result.get(1));

        verify(eventRepository).findByOrganizationNameIgnoreCase(organization);
        verify(eventMapper).eventToDto(e1);
        verify(eventMapper).eventToDto(e2);
        verifyNoMoreInteractions(eventRepository, eventMapper);
    }

    @Test
    void getEventsByOrganization_noEvents_returnsEmptyList() {
        // given
        String organization = "Unknown Org";
        when(eventRepository.findByOrganizationNameIgnoreCase(organization))
            .thenReturn(List.of());

        // when
        List<EventDto> result = searchService.getEventsByOrganization(organization);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(eventRepository).findByOrganizationNameIgnoreCase(organization);
        verifyNoInteractions(eventMapper);
    }

    @Test
    void getEventsByOrganization_nullOrganization_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                     () -> searchService.getEventsByOrganization(null));

        verifyNoInteractions(eventRepository, eventMapper);
    }

    @Test
    void searchOrganizations_queryReturnsDistinctOrganizationsMappedToDto() {
        // given
        when(eventRepository.findDistinctOrganizationNamesByQuery("live"))
            .thenReturn(List.of("Live Nation", "Livehouse"));

        // when
        List<OrganizationResultDto> result = searchService.searchOrganizations("live");

        // then
        assertEquals(2, result.size());
        assertEquals("Live Nation", result.get(0).organizationName());
        assertEquals("Livehouse", result.get(1).organizationName());

        verify(eventRepository).findDistinctOrganizationNamesByQuery("live");
    }

    @Test
    void searchOrganizations_queryNoMatches_returnsEmptyList() {
        // given
        when(eventRepository.findDistinctOrganizationNamesByQuery("zzz"))
            .thenReturn(List.of());

        // when
        List<OrganizationResultDto> result = searchService.searchOrganizations("zzz");

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(eventRepository).findDistinctOrganizationNamesByQuery("zzz");
    }

    @Test
    void searchOrganizations_blankQuery_returnsAllDistinctOrganizations() {
        // given
        when(eventRepository.findDistinctOrganizationNames())
            .thenReturn(List.of("Org A", "Org B"));

        // when
        List<OrganizationResultDto> result = searchService.searchOrganizations("   ");

        // then
        assertEquals(2, result.size());
        assertEquals("Org A", result.get(0).organizationName());
        assertEquals("Org B", result.get(1).organizationName());

        verify(eventRepository).findDistinctOrganizationNames();
        verify(eventRepository, never()).findDistinctOrganizationNamesByQuery(anyString());
    }


    @Test
    void getPerformancesByLocation_returnsMappedPerformances() {
        // given
        String city = "Vienna";
        String venue = "Stadthalle";

        Performance p1 = new Performance();
        p1.setPerformanceId(1L);

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);

        when(performanceRepository.findByCityIgnoreCaseAndVenueIgnoreCase(city, venue))
            .thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, null, null, city, venue);
        PerformanceDto pd2 = new PerformanceDto(2L, null, null, city, venue);

        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);
        when(eventMapper.performanceToDto(p2)).thenReturn(pd2);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);

        PerformanceResultDto rd2 = new PerformanceResultDto();
        rd2.setPerformanceId(2L);

        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);
        when(searchMapper.performanceDtoToResultDto(pd2)).thenReturn(rd2);

        // when
        List<PerformanceResultDto> result = searchService.getPerformancesByLocation(city, venue);

        // then
        assertEquals(2, result.size());
        assertSame(rd1, result.get(0));
        assertSame(rd2, result.get(1));

        verify(performanceRepository).findByCityIgnoreCaseAndVenueIgnoreCase(city, venue);
        verify(eventMapper).performanceToDto(p1);
        verify(eventMapper).performanceToDto(p2);
        verify(searchMapper).performanceDtoToResultDto(pd1);
        verify(searchMapper).performanceDtoToResultDto(pd2);
    }

    @Test
    void getPerformancesByLocation_noPerformances_returnsEmptyList() {
        // given
        String city = "Vienna";
        String venue = "Unknown";

        when(performanceRepository.findByCityIgnoreCaseAndVenueIgnoreCase(city, venue))
            .thenReturn(List.of());

        // when
        List<PerformanceResultDto> result = searchService.getPerformancesByLocation(city, venue);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(performanceRepository).findByCityIgnoreCaseAndVenueIgnoreCase(city, venue);
        verifyNoInteractions(eventMapper);
        verifyNoInteractions(searchMapper);
    }

    @Test
    void getPerformancesByLocation_nullCityOrVenue_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                     () -> searchService.getPerformancesByLocation(null, "X"));

        assertThrows(IllegalArgumentException.class,
                     () -> searchService.getPerformancesByLocation("Vienna", null));

        verifyNoInteractions(performanceRepository, eventMapper, searchMapper);
    }

    @Test
    void searchLocations_noFilters_returnsAllDistinctLocations() {
        // given
        when(performanceRepository.findDistinctLocations())
            .thenReturn(List.of(
                new Object[]{"Vienna", "Stadthalle"},
                new Object[]{"Graz", "Opera"}
            ));

        // when
        List<LocationResultDto> result = searchService.searchLocations(null, null);

        // then
        assertEquals(2, result.size());
        assertEquals("Vienna", result.get(0).city());
        assertEquals("Stadthalle", result.get(0).venue());
        assertEquals("Graz", result.get(1).city());
        assertEquals("Opera", result.get(1).venue());

        verify(performanceRepository).findDistinctLocations();
        verify(performanceRepository, never()).findDistinctLocationsByCityAndVenue(anyString(), anyString());
    }

    @Test
    void searchLocations_filtersByCityAndVenue_usingContainsIgnoreCase() {
        // given
        when(performanceRepository.findDistinctLocationsByCityAndVenue("vie", "hall"))
            .thenReturn(List.<Object[]>of(new Object[]{"Vienna", "Stadthalle"}));

        // when
        List<LocationResultDto> result = searchService.searchLocations("vie", "hall");

        // then
        assertEquals(1, result.size());
        assertEquals("Vienna", result.get(0).city());
        assertEquals("Stadthalle", result.get(0).venue());

        verify(performanceRepository).findDistinctLocationsByCityAndVenue("vie", "hall");
    }

    @Test
    void searchLocations_noMatches_returnsEmptyList() {
        // given
        when(performanceRepository.findDistinctLocationsByCityAndVenue("zzz", "yyy"))
            .thenReturn(List.of());

        // when
        List<LocationResultDto> result = searchService.searchLocations("zzz", "yyy");

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(performanceRepository).findDistinctLocationsByCityAndVenue("zzz", "yyy");
    }
    @Test
    void searchEvents_queryMatchesTitleOrDescription_caseInsensitive_contains() {
        // given
        Event e1 = new Event();
        e1.setEventId(1L);
        e1.setTitle("Rock Concert");
        e1.setDescription("Live music in Vienna");
        e1.setOrganizationName("Org A");

        Event e2 = new Event();
        e2.setEventId(2L);
        e2.setTitle("Ballet Night");
        e2.setDescription("Classic theater performance");
        e2.setOrganizationName("Org B");

        when(eventRepository.findAll()).thenReturn(List.of(e1, e2));

        EventSearchResultDto d1 = new EventSearchResultDto();
        d1.setId(1L);
        d1.setTitle("Rock Concert");
        d1.setDescription("Live music in Vienna");
        d1.setOrganizationName("Org A");
        // fromPrice later

        when(searchMapper.eventToSearchResultDto(e1)).thenReturn(d1);


        when(searchPricingRepository.findMinPriceByEventIds(List.of(1L)))
            .thenReturn(Map.of(1L, 20.0));

        EventSearchDto criteria = new EventSearchDto();
        criteria.setQuery("rock"); // should find e1 through title

        // when
        List<EventSearchResultDto> result = searchService.searchEvents(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(d1, result.get(0));
        assertEquals(20.0, result.get(0).getFromPrice());

        verify(eventRepository).findAll();
        verify(searchMapper).eventToSearchResultDto(e1);
        verify(searchMapper, never()).eventToSearchResultDto(e2);

        verify(searchPricingRepository).findMinPriceByEventIds(List.of(1L));
    }

    @Test
    void searchEvents_categoryAndQueryAreCombinedWithAndLogic() {
        // given
        Event e1 = new Event();
        e1.setEventId(1L);
        e1.setTitle("Rock Concert");
        e1.setDescription("Live");
        e1.setCategory(EventCategory.CONCERT);

        Event e2 = new Event();
        e2.setEventId(2L);
        e2.setTitle("Rock Comedy Show");
        e2.setDescription("Fun");
        e2.setCategory(EventCategory.COMEDY);

        when(eventRepository.findAll()).thenReturn(List.of(e1, e2));

        EventSearchResultDto d1 = new EventSearchResultDto();
        d1.setId(1L);
        d1.setTitle("Rock Concert");
        d1.setDescription("Live");
        d1.setCategory(EventCategory.CONCERT);

        when(searchMapper.eventToSearchResultDto(e1)).thenReturn(d1);

        when(searchPricingRepository.findMinPriceByEventIds(List.of(1L)))
            .thenReturn(Map.of(1L, 15.0));

        EventSearchDto criteria = new EventSearchDto();
        criteria.setQuery("rock");
        criteria.setCategory(EventCategory.CONCERT);

        // when
        List<EventSearchResultDto> result = searchService.searchEvents(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(d1, result.get(0));
        assertEquals(15.0, result.get(0).getFromPrice());

        verify(eventRepository).findAll();
        verify(searchMapper).eventToSearchResultDto(e1);
        verify(searchMapper, never()).eventToSearchResultDto(e2);

        verify(searchPricingRepository).findMinPriceByEventIds(List.of(1L));
    }

    @Test
    void searchEvents_durationWithTolerance_filtersCorrectly() {
        // given
        Event e1 = new Event();
        e1.setEventId(1L);
        e1.setTitle("Event 60");
        e1.setDuration(60);

        Event e2 = new Event();
        e2.setEventId(2L);
        e2.setTitle("Event 100");
        e2.setDuration(100);

        when(eventRepository.findAll()).thenReturn(List.of(e1, e2));

        EventSearchResultDto d1 = new EventSearchResultDto();
        d1.setId(1L);
        d1.setTitle("Event 60");

        when(searchMapper.eventToSearchResultDto(e1)).thenReturn(d1);

        when(searchPricingRepository.findMinPriceByEventIds(List.of(1L)))
            .thenReturn(Map.of(1L, 30.0));

        EventSearchDto criteria = new EventSearchDto();
        criteria.setDurationMinutes(70);
        criteria.setDurationToleranceMinutes(15); // допускаем 55..85 → e1 подходит, e2 нет

        // when
        List<EventSearchResultDto> result = searchService.searchEvents(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(d1, result.get(0));
        assertEquals(30.0, result.get(0).getFromPrice());

        verify(eventRepository).findAll();
        verify(searchMapper).eventToSearchResultDto(e1);
        verify(searchMapper, never()).eventToSearchResultDto(e2);

        verify(searchPricingRepository).findMinPriceByEventIds(List.of(1L));
    }


    @Test
    void searchEvents_nullCriteria_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> searchService.searchEvents(null));
        verifyNoInteractions(eventRepository, eventMapper);
    }


    @Test
    void searchPerformances_queryMatchesCityOrVenue_caseInsensitive_contains() {
        // given
        Performance p1 = new Performance();
        p1.setPerformanceId(1L);
        p1.setCity("Vienna");
        p1.setVenue("Stadthalle");

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);
        p2.setCity("Graz");
        p2.setVenue("Opera");

        when(performanceRepository.findAll()).thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, null, null, "Vienna", "Stadthalle");
        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);
        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);

        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setQuery("vien");

        // when
        List<PerformanceResultDto> result = searchService.searchPerformances(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(rd1, result.get(0));

        verify(performanceRepository).findAll();
        verify(eventMapper).performanceToDto(p1);
        verify(searchMapper).performanceDtoToResultDto(pd1);

        verify(eventMapper, never()).performanceToDto(p2);

        verify(searchMapper, times(1)).performanceDtoToResultDto(any());
    }


    @Test
    void searchPerformances_filtersByCityAndVenue_andCombinesWithAndLogic() {
        // given
        Performance p1 = new Performance();
        p1.setPerformanceId(1L);
        p1.setCity("Vienna");
        p1.setVenue("Stadthalle");

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);
        p2.setCity("Vienna");
        p2.setVenue("Opera"); //another venue

        when(performanceRepository.findAll()).thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, null, null, "Vienna", "Stadthalle");
        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);
        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);

        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setCity("vienna");
        criteria.setVenue("stad");

        // when
        List<PerformanceResultDto> result = searchService.searchPerformances(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(rd1, result.get(0));

        verify(performanceRepository).findAll();
        verify(eventMapper).performanceToDto(p1);
        verify(searchMapper).performanceDtoToResultDto(pd1);

        verify(eventMapper, never()).performanceToDto(p2);
    }

    @Test
    void searchPerformances_dateAndTimeTolerance_filtersCorrectly() {
        // given
        Performance p1 = new Performance();
        p1.setPerformanceId(1L);
        p1.setDate(LocalDate.of(2026, 1, 10));
        p1.setTime(LocalTime.of(20, 0));
        p1.setCity("Vienna");
        p1.setVenue("Stadthalle");

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);
        p2.setDate(LocalDate.of(2026, 1, 20)); // далеко
        p2.setTime(LocalTime.of(22, 0));
        p2.setCity("Vienna");
        p2.setVenue("Stadthalle");

        when(performanceRepository.findAll()).thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, p1.getDate(), p1.getTime(), "Vienna", "Stadthalle");
        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);
        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);

        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setDate(LocalDate.of(2026, 1, 11));
        criteria.setDateToleranceDays(2); //  9..13 -> p1 passt
        criteria.setTime(LocalTime.of(20, 30));
        criteria.setTimeToleranceMinutes(45); // 19:45..21:15 -> p1 passt

        // when
        List<PerformanceResultDto> result = searchService.searchPerformances(criteria);

        // then
        assertEquals(1, result.size());
        assertSame(rd1, result.get(0));

        verify(eventMapper, never()).performanceToDto(p2);
    }

    @Test
    void searchPerformances_nullCriteria_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> searchService.searchPerformances(null));
        verifyNoInteractions(performanceRepository, eventMapper, searchMapper);
    }


    @Test
    void filterPerformancesByPrice_standing_inRange_includedAndEnriched() {
        // given
        Performance p = new Performance();
        p.setPerformanceId(1L);
        p.setStandingPrice(50.0);
        p.setStandingAvailability(100);

        Event e = new Event();
        e.setTitle("Rock Concert");
        p.setEvent(e);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        p.setVenueLayout(layout);

        when(performanceRepository.findAll()).thenReturn(List.of(p));

        PerformanceDto pd = new PerformanceDto(1L, null, null, "Vienna", "Venue A");
        when(eventMapper.performanceToDto(p)).thenReturn(pd);

        PerformanceResultDto rd = new PerformanceResultDto();
        rd.setPerformanceId(1L);
        when(searchMapper.performanceDtoToResultDto(pd)).thenReturn(rd);

        // when
        List<PerformanceResultDto> result = searchService.filterPerformancesByPrice(40.0, 60.0);

        // then
        assertEquals(1, result.size());
        PerformanceResultDto out = result.get(0);

        assertEquals(50.0, out.getFromPrice());
        assertEquals(100, out.getAvailability());
        assertEquals(VenueType.STANDING, out.getVenueType());
        assertEquals("Rock Concert", out.getEventName());

        verify(seatmapSeatRepository, never()).findMinAvailableSeatPrice(any());
        verify(seatmapSectorRepository, never()).findMinAvailableSectorPrice(any());
    }


    @Test
    void filterPerformancesByPrice_seated_usesSeatRepoMinPriceAndAvailability() {
        // given
        Performance p = new Performance();
        p.setPerformanceId(2L);

        Event e = new Event();
        e.setTitle("Ballet");
        p.setEvent(e);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SEATED);
        p.setVenueLayout(layout);

        when(performanceRepository.findAll()).thenReturn(List.of(p));

        when(seatmapSeatRepository.findMinAvailableSeatPrice(2L)).thenReturn(25.0);
        when(seatmapSeatRepository.countAvailableSeats(2L)).thenReturn(10L);

        PerformanceDto pd = new PerformanceDto(2L, null, null, "Vienna", "Venue B");
        when(eventMapper.performanceToDto(p)).thenReturn(pd);

        PerformanceResultDto rd = new PerformanceResultDto();
        rd.setPerformanceId(2L);
        when(searchMapper.performanceDtoToResultDto(pd)).thenReturn(rd);

        // when
        List<PerformanceResultDto> result = searchService.filterPerformancesByPrice(20.0, 30.0);

        // then
        assertEquals(1, result.size());
        PerformanceResultDto out = result.get(0);

        assertEquals(25.0, out.getFromPrice());
        assertEquals(10, out.getAvailability());
        assertEquals(VenueType.SEATED, out.getVenueType());
        assertEquals("Ballet", out.getEventName());

        verify(seatmapSeatRepository).findMinAvailableSeatPrice(2L);
        verify(seatmapSeatRepository).countAvailableSeats(2L);
    }


    @Test
    void filterPerformancesByPrice_sector_usesSectorRepoMinPriceAndAvailability() {
        // given
        Performance p = new Performance();
        p.setPerformanceId(3L);

        Event e = new Event();
        e.setTitle("Festival");
        p.setEvent(e);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.SECTOR);
        p.setVenueLayout(layout);

        when(performanceRepository.findAll()).thenReturn(List.of(p));

        when(seatmapSectorRepository.findMinAvailableSectorPrice(3L)).thenReturn(30.0);
        when(seatmapSectorRepository.sumAvailableInSectors(3L)).thenReturn(200L);

        PerformanceDto pd = new PerformanceDto(3L, null, null, "Graz", "Venue C");
        when(eventMapper.performanceToDto(p)).thenReturn(pd);

        PerformanceResultDto rd = new PerformanceResultDto();
        rd.setPerformanceId(3L);
        when(searchMapper.performanceDtoToResultDto(pd)).thenReturn(rd);

        // when
        List<PerformanceResultDto> result = searchService.filterPerformancesByPrice(29.0, 31.0);

        // then
        assertEquals(1, result.size());
        PerformanceResultDto out = result.get(0);

        assertEquals(30.0, out.getFromPrice());
        assertEquals(200, out.getAvailability());
        assertEquals(VenueType.SECTOR, out.getVenueType());
        assertEquals("Festival", out.getEventName());

        verify(seatmapSectorRepository).findMinAvailableSectorPrice(3L);
        verify(seatmapSectorRepository).sumAvailableInSectors(3L);
    }


    @Test
    void filterPerformancesByPrice_outsideRange_excluded() {
        // given
        Performance p = new Performance();
        p.setPerformanceId(4L);
        p.setStandingPrice(100.0);
        p.setStandingAvailability(50);

        Event e = new Event();
        e.setTitle("Expensive");
        p.setEvent(e);

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);
        p.setVenueLayout(layout);

        when(performanceRepository.findAll()).thenReturn(List.of(p));

        // when
        List<PerformanceResultDto> result = searchService.filterPerformancesByPrice(10.0, 50.0);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(eventMapper, never()).performanceToDto(any());
        verify(searchMapper, never()).performanceDtoToResultDto(any());
    }



    @Test
    void searchPerformances_cityAndPriceRange_combinedWithAndLogic() {
        Performance p1 = new Performance();
        p1.setPerformanceId(1L);
        p1.setCity("Vienna");
        p1.setVenue("Stadthalle");
        p1.setStandingPrice(50.0);
        p1.setStandingAvailability(100);

        Event e1 = new Event();
        e1.setTitle("Rock");
        p1.setEvent(e1);

        VenueLayout l1 = new VenueLayout();
        l1.setType(VenueType.STANDING);
        p1.setVenueLayout(l1);

        Performance p2 = new Performance();
        p2.setPerformanceId(2L);
        p2.setCity("Vienna");
        p2.setVenue("Stadthalle");
        p2.setStandingPrice(120.0); // вне диапазона
        p2.setStandingAvailability(10);

        Event e2 = new Event();
        e2.setTitle("Other");
        p2.setEvent(e2);

        VenueLayout l2 = new VenueLayout();
        l2.setType(VenueType.STANDING);
        p2.setVenueLayout(l2);

        when(performanceRepository.findAll()).thenReturn(List.of(p1, p2));

        PerformanceDto pd1 = new PerformanceDto(1L, null, null, "Vienna", "Stadthalle");
        when(eventMapper.performanceToDto(p1)).thenReturn(pd1);

        PerformanceResultDto rd1 = new PerformanceResultDto();
        rd1.setPerformanceId(1L);
        when(searchMapper.performanceDtoToResultDto(pd1)).thenReturn(rd1);

        PerformanceSearchDto c = new PerformanceSearchDto();
        c.setCity("vienna");
        c.setMinPrice(40.0);
        c.setMaxPrice(60.0);

        List<PerformanceResultDto> result = searchService.searchPerformances(c);

        assertEquals(1, result.size());
        assertSame(rd1, result.get(0));
        assertEquals(50.0, result.get(0).getFromPrice());
        assertEquals(100, result.get(0).getAvailability());

        // p2 должен отфильтроваться ДО маппинга
        verify(eventMapper, never()).performanceToDto(p2);
        verify(searchMapper, never()).performanceDtoToResultDto(argThat(dto -> dto != null && dto.performanceId().equals(2L)));
    }


    @Test
    void searchPerformances_invalidPriceRange_throwsIllegalArgumentException() {
        PerformanceSearchDto c = new PerformanceSearchDto();
        c.setMinPrice(100.0);
        c.setMaxPrice(50.0);

        assertThrows(IllegalArgumentException.class, () -> searchService.searchPerformances(c));

        verifyNoInteractions(performanceRepository, eventMapper, searchMapper);
    }




    @Test
    void performancesByEventIds_nullEventIds_returnsEmptyAndDoesNotHitRepo() {
        // given
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(null);

        // when
        List<PerformanceResultDto> res = searchService.performancesByEventIds(req);

        // then
        assertNotNull(res);
        assertTrue(res.isEmpty());

        verifyNoInteractions(performanceRepository, seatmapSectorJpaRepository, seatmapSeatJpaRepository);
    }

    @Test
    void performancesByEventIds_emptyEventIds_returnsEmptyAndDoesNotHitRepo() {
        // given
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(List.of());

        // when
        List<PerformanceResultDto> res = searchService.performancesByEventIds(req);

        // then
        assertNotNull(res);
        assertTrue(res.isEmpty());

        verifyNoInteractions(performanceRepository, seatmapSectorJpaRepository, seatmapSeatJpaRepository);
    }


    @Test
    void performancesByEventIds_validRequest_callsRepoWithParsedFilters_andMapsAllFields() {
        // given
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(List.of(10L, 20L));
        req.setDate("2026-01-18");
        req.setTime("19:30");
        req.setCity("  vieNNa  ");
        req.setVenue("  Stadthalle ");
        req.setMinPrice(10.0);
        req.setMaxPrice(99.0);

        Event e = new Event();
        e.setTitle("Festival Live");

        VenueLayout layout = new VenueLayout();
        layout.setType(VenueType.STANDING);

        Performance p = new Performance();
        p.setPerformanceId(777L);
        p.setEvent(e);
        p.setDate(LocalDate.of(2026, 1, 18));
        p.setTime(LocalTime.of(19, 30));
        p.setCity("Vienna");
        p.setVenue("Stadthalle");
        p.setStandingPrice(55.0);
        p.setStandingAvailability(123);
        p.setVenueLayout(layout);

        when(performanceRepository.findByEventIdsWithFilters(
            eq(List.of(10L, 20L)),
            eq(LocalDate.of(2026, 1, 18)),
            eq(LocalTime.of(19, 30)),
            eq("vieNNa".trim()),
            eq("Stadthalle"),
            isNull(),
            isNull()
        )).thenReturn(List.of(p));

        //mock pricing repo instead of 3 repo calls
        when(searchPricingRepository.findMinPriceByPerformanceIds(eq(List.of(777L))))
            .thenReturn(Map.of(777L, 34.0));

        // when
        List<PerformanceResultDto> res = searchService.performancesByEventIds(req);

        // then
        assertEquals(1, res.size());
        PerformanceResultDto dto = res.get(0);

        assertEquals(777L, dto.getPerformanceId());
        assertEquals("Festival Live", dto.getEventName());
        assertEquals(LocalDate.of(2026, 1, 18), dto.getDate());
        assertEquals(LocalTime.of(19, 30), dto.getTime());
        assertEquals("Vienna", dto.getCity());
        assertEquals("Stadthalle", dto.getVenue());

        assertEquals(34.0, dto.getFromPrice());
        assertEquals(123, dto.getAvailability());
        assertEquals(VenueType.STANDING, dto.getVenueType());

        verify(performanceRepository, times(1)).findByEventIdsWithFilters(
            eq(List.of(10L, 20L)),
            eq(LocalDate.of(2026, 1, 18)),
            eq(LocalTime.of(19, 30)),
            eq("vieNNa".trim()),
            eq("Stadthalle"),
            isNull(),
            isNull()
        );

        verify(searchPricingRepository, times(1)).findMinPriceByPerformanceIds(eq(List.of(777L)));

        verifyNoMoreInteractions(performanceRepository, searchPricingRepository);
    }



    @Test
    void performancesByEventIds_blankCityVenue_passesNullToRepo() {
        // given
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(List.of(1L));
        req.setCity("   ");   // blank -> null
        req.setVenue("");     // blank -> null

        when(performanceRepository.findByEventIdsWithFilters(
            eq(List.of(1L)),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull()
        )).thenReturn(List.of());

        // when
        List<PerformanceResultDto> res = searchService.performancesByEventIds(req);

        // then
        assertNotNull(res);
        assertTrue(res.isEmpty());

        verify(performanceRepository).findByEventIdsWithFilters(
            eq(List.of(1L)),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull()
        );

        // perfs empty => no min-price calls
        verify(performanceRepository, never()).minStandingPriceByPerformanceIds(any());
        verifyNoInteractions(seatmapSectorJpaRepository, seatmapSeatJpaRepository);

        verifyNoMoreInteractions(performanceRepository);
    }


    private static PerformanceMinPriceProjection proj(Long id, Double price) {
        return new PerformanceMinPriceProjection() {
            @Override public Long getPerformanceId() { return id; }
            @Override public Double getMinPrice() { return price; }
        };
    }

}
