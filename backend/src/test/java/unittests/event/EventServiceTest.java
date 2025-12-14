package unittests.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.api.mapper.EventMapper;
import ticketline.application.CartService;
import ticketline.application.EventService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//todo fix this test class
@Disabled
public class EventServiceTest {

    private EventRepository eventRepository;
    private PerformanceRepository performanceRepository;
    private EventMapper eventMapper;
    private CartService cartService;
    private EventService service;

    /**
     * Sets up a fresh EventServiceImpl with mocked repositories and
     * a mocked CartService before each test, including a small in-memory
     * data set of events and performances.
     */
    @BeforeEach
    void setUp() throws Exception {
        eventRepository = mock(EventRepository.class);
        performanceRepository = mock(PerformanceRepository.class);
        eventMapper = new EventMapper();
        cartService = mock(CartService.class);
        //service = new EventServiceImpl(eventRepository, performanceRepository, eventMapper, cartService);

        // use mocked Event objects so we don't need reflection to set private fields
        Event event1 = mock(Event.class);
        when(event1.getEventId()).thenReturn(1L);
        when(event1.getTitle()).thenReturn("Concert A");
        when(event1.getDescription()).thenReturn("Desc A");
        when(event1.getDuration()).thenReturn(120);
        when(event1.getOrganizationName()).thenReturn("Org A");

        Event event2 = mock(Event.class);
        when(event2.getEventId()).thenReturn(2L);
        when(event2.getTitle()).thenReturn("Play B");
        when(event2.getDescription()).thenReturn("Desc B");
        when(event2.getDuration()).thenReturn(90);
        when(event2.getOrganizationName()).thenReturn("Org B");

        Performance p100 = spy(new Performance());
        p100.setDate(LocalDate.now());
        p100.setTime(LocalTime.of(20, 0));
        //p100.setPrice(25.0);
        p100.setCity("CityX");
        p100.setVenue("Venue1");
        //p100.setAvailableTickets(5);
        doReturn(100L).when(p100).getPerformanceId();

        Performance p101 = spy(new Performance());
        p101.setDate(LocalDate.now().plusDays(1));
        p101.setTime(LocalTime.of(20, 0));
        //p101.setPrice(30.0);
        p101.setCity("CityX");
        p101.setVenue("Venue1");
        //p101.setAvailableTickets(0);
        doReturn(101L).when(p101).getPerformanceId();

        Performance p200 = spy(new Performance());
        p200.setDate(LocalDate.now().plusDays(2));
        p200.setTime(LocalTime.of(20, 0));
        //p200.setPrice(10.0);
        p200.setCity("CityY");
        p200.setVenue("Venue2");
        //p200.setAvailableTickets(3);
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
        assertTrue(events.stream().anyMatch(e -> e.id() == 1L && "Concert A".equals(e.title())));
        assertTrue(events.stream().anyMatch(e -> e.id() == 2L && "Play B".equals(e.title())));
    }

    /**
     * Verifies that getEventById returns the matching event when it exists.
     */
    @Test
    void getEventById_existing_returnsEvent() {
        EventDto e = service.getEventById(1L);
        assertEquals(1L, e.id());
        assertEquals("Concert A", e.title());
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
        //assertEquals(5, p.availableTickets());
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
     * Happy-path test for reserveTickets: decrements available tickets,
     * persists the performance and adds tickets to the user's cart.
     */
    @Test
    void reserveTickets_success_decrementsAvailable_and_verifiesInteractions() {
        long userId = 10L;
        long perfId = 100L;

        Performance beforePerf = performanceRepository.findByPerformanceId(perfId);
        //int before = beforePerf.getAvailableTickets();

        service.reserveTickets(userId, perfId, 2);

        Performance afterPerf = performanceRepository.findByPerformanceId(perfId);
        //assertEquals(before - 2, afterPerf.getAvailableTickets());
        verify(performanceRepository, times(1)).save(afterPerf);
        verify(cartService, times(1)).addTicketToCart(userId, perfId, 2);
    }

    /**
     * Verifies that reserveTickets rejects a quantity of zero by throwing
     * ValidationException and does not persist or update any cart.
     */
    @Test
    void reserveTickets_zero_throwsValidation() {
        long userId = 10L;
        long perfId = 100L;
        assertThrows(ValidationException.class, () -> service.reserveTickets(userId, perfId, 0));
        verify(performanceRepository, never()).save(any());
        verify(cartService, never()).addTicketToCart(anyLong(), anyLong(), anyInt());
    }

    /**
     * Ensures that trying to reserve more tickets than available results
     * in an IllegalArgumentException and no persistence or cart updates.
     */
    @Test
    void reserveTickets_insufficientTickets_throwsIllegalArgument() {
        long userId = 10L;
        long perfId = 101L; // available 0
        assertThrows(IllegalArgumentException.class, () -> service.reserveTickets(userId, perfId, 1));
        verify(performanceRepository, never()).save(any());
        verify(cartService, never()).addTicketToCart(anyLong(), anyLong(), anyInt());
    }

    /**
     * Verifies that reserveTickets throws NotFoundException when the
     * performance id does not exist.
     */
    @Test
    void reserveTickets_missingPerformance_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> service.reserveTickets(10L, 9999L, 1));
    }

}