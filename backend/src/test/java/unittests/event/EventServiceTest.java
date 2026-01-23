package unittests.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.api.mapper.EventMapper;
import ticketline.application.CartService;
import ticketline.application.EventService;
import ticketline.application.impl.EventServiceImpl;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.VenueLayoutRepository;
import ticketline.domain.repository.VenueSeatRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.storage.ImageStorage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

public class EventServiceTest {

    private EventRepository eventRepository;
    private PerformanceRepository performanceRepository;
    private SeatmapSectorJpaRepository seatmapSectorJpaRepository;
    private SeatmapSeatJpaRepository seatmapSeatJpaRepository;
    private VenueSeatRepository venueSeatRepository;
    private VenueLayoutRepository venueLayoutRepository;
    private CartService cartService;

    private EventMapper eventMapper;
    private EventService service;
    private ImageStorage imageStorage;

    /**
     * Sets up a fresh EventServiceImpl with mocked repositories and
     * a small in-memory data set of events and performances.
     */
    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        performanceRepository = mock(PerformanceRepository.class);
        seatmapSectorJpaRepository = mock(SeatmapSectorJpaRepository.class);
        seatmapSeatJpaRepository = mock(SeatmapSeatJpaRepository.class);
        venueSeatRepository = mock(VenueSeatRepository.class);
        venueLayoutRepository = mock(VenueLayoutRepository.class);
        cartService = mock(CartService.class);
        imageStorage = mock(ImageStorage.class);

        eventMapper = new EventMapper();

        service = new EventServiceImpl(
            eventRepository,
            performanceRepository,
            eventMapper,
            cartService,
            seatmapSectorJpaRepository,
            seatmapSeatJpaRepository,
            venueSeatRepository,
            imageStorage,
            venueLayoutRepository
        );

        // use mocked Event objects so we don't need reflection to set private fields
        Event event1 = mock(Event.class);
        when(event1.getEventId()).thenReturn(1L);
        when(event1.getTitle()).thenReturn("Concert A");
        when(event1.getDescription()).thenReturn("Desc A");
        when(event1.getImage()).thenReturn("image-a.jpg");
        when(event1.getDuration()).thenReturn(120);
        when(event1.getOrganizationName()).thenReturn("Org A");

        Event event2 = mock(Event.class);
        when(event2.getEventId()).thenReturn(2L);
        when(event2.getTitle()).thenReturn("Play B");
        when(event2.getDescription()).thenReturn("Desc B");
        when(event2.getImage()).thenReturn("image-b.jpg");
        when(event2.getDuration()).thenReturn(90);
        when(event2.getOrganizationName()).thenReturn("Org B");

        LocalDate baseDate = LocalDate.of(2024, 1, 15);

        Performance p100 = spy(new Performance());
        p100.setDate(baseDate);
        p100.setTime(LocalTime.of(20, 0));
        p100.setCity("CityX");
        p100.setVenue("Venue1");
        doReturn(100L).when(p100).getPerformanceId();

        Performance p101 = spy(new Performance());
        p101.setDate(baseDate.plusDays(1));
        p101.setTime(LocalTime.of(20, 0));
        p101.setCity("CityX");
        p101.setVenue("Venue1");
        doReturn(101L).when(p101).getPerformanceId();

        Performance p200 = spy(new Performance());
        p200.setDate(baseDate.plusDays(2));
        p200.setTime(LocalTime.of(20, 0));
        p200.setCity("CityY");
        p200.setVenue("Venue2");
        doReturn(200L).when(p200).getPerformanceId();

        when(event1.getPerformances()).thenReturn(Arrays.asList(p100, p101));
        when(event2.getPerformances()).thenReturn(Collections.singletonList(p200));

        when(eventRepository.findAll()).thenReturn(Arrays.asList(event1, event2));
        when(eventRepository.findByEventId(1L)).thenReturn(event1);
        when(eventRepository.findByEventId(2L)).thenReturn(event2);
        when(eventRepository.findByEventId(999L)).thenReturn(null);

        when(performanceRepository.findByPerformanceId(100L)).thenReturn(p100);
        when(performanceRepository.findByPerformanceId(101L)).thenReturn(p101);
        when(performanceRepository.findByPerformanceId(200L)).thenReturn(p200);
        when(performanceRepository.findByPerformanceId(9999L)).thenReturn(null);
    }

    /**
     * Ensures that getAllEvents returns all events mapped to DTOs.
     */
    @Test
    void getAllEvents_returnsAllEvents() {
        var events = service.getAllEvents().toList();
        assertEquals(2, events.size());

        assertTrue(events.stream().anyMatch(e ->
            e.id() == 1L
                && "Concert A".equals(e.title())
                && "Desc A".equals(e.description())
                && "image-a.jpg".equals(e.image())
                && e.duration() == 120
                && "Org A".equals(e.organizationName())
        ));

        assertTrue(events.stream().anyMatch(e ->
            e.id() == 2L
                && "Play B".equals(e.title())
                && "Desc B".equals(e.description())
                && "image-b.jpg".equals(e.image())
                && e.duration() == 90
                && "Org B".equals(e.organizationName())
        ));
    }

    /**
     * Verifies that getEventById returns the matching event when it exists.
     */
    @Test
    void getEventById_existing_returnsEvent() {
        EventDto e = service.getEventById(1L);
        assertEquals(1L, e.id());
        assertEquals("Concert A", e.title());
        assertEquals("Desc A", e.description());
        assertEquals("image-a.jpg", e.image());
        assertEquals(120, e.duration());
        assertEquals("Org A", e.organizationName());
    }

    /**
     * Verifies that getEventById throws NotFoundException for an unknown id.
     */
    @Test
    void getEventById_nonExisting_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> service.getEventById(999L));
    }

    /**
     * Ensures that getAllPerformancesByEventId returns all performances
     * for an existing event.
     */
    @Test
    void getAllPerformancesByEventId_existing_returnsPerformances() {
        var perfs = service.getAllPerformancesByEventId(1L);
        assertEquals(2, perfs.size());
        assertTrue(perfs.stream().anyMatch(p -> p.performanceId() == 100L));
        assertTrue(perfs.stream().anyMatch(p -> p.performanceId() == 101L));
    }

    /**
     * Ensures that getAllPerformancesByEventId returns an empty list
     * when the event exists but has no performances.
     */
    @Test
    void getAllPerformancesByEventId_noPerformances_returnsEmptyList() {
        Event emptyEvent = mock(Event.class);
        when(emptyEvent.getEventId()).thenReturn(3L);
        when(emptyEvent.getPerformances()).thenReturn(Collections.emptyList());
        when(eventRepository.findByEventId(3L)).thenReturn(emptyEvent);

        var perfs = service.getAllPerformancesByEventId(3L);
        assertTrue(perfs.isEmpty());
    }

    /**
     * Verifies that getAllPerformancesByEventId throws NotFoundException
     * when the event does not exist.
     */
    @Test
    void getAllPerformancesByEventId_eventMissing_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> service.getAllPerformancesByEventId(999L));
    }

    /**
     * Ensures that getPerformanceById returns the matching performance
     * DTO when the performance exists.
     */
    @Test
    void getPerformanceById_existing_returnsPerformance() {
        PerformanceDto p = service.getPerformanceById(100L);
        assertEquals(100L, p.performanceId());
        assertEquals(LocalDate.of(2024, 1, 15), p.date());
        assertEquals(LocalTime.of(20, 0), p.time());
        assertEquals("CityX", p.city());
        assertEquals("Venue1", p.venue());
    }

    /**
     * Verifies that getPerformanceById throws NotFoundException when the
     * performance is missing.
     */
    @Test
    void getPerformanceById_missing_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> service.getPerformanceById(9999L));
    }

    /**
     * Ensures that getAllEvents returns an empty list when no events exist.
     */
    @Test
    void getAllEvents_empty_returnsEmptyList() {
        when(eventRepository.findAll()).thenReturn(Collections.emptyList());
        var events = service.getAllEvents().toList();
        assertTrue(events.isEmpty());
    }
}
