package ticketline.application.impl;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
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

import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.invoke.MethodHandles;

@Service
@Validated
public class EventServiceImpl implements EventService {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;
    private final EventMapper eventMapper;
    private final CartService cartService;

    public EventServiceImpl(EventRepository eventRepository, PerformanceRepository performanceRepository, EventMapper eventMapper, CartService cartService) {
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
        this.eventMapper = eventMapper;
        this.cartService = cartService;
    }

    @Override
    public Stream<EventDto> getAllEvents() {
        LOG.debug("getAllEvents called");
        return eventRepository.findAll().stream().map(eventMapper :: eventToDto);
    }

    @Override
    public EventDto getEventById(long id) {
        LOG.debug("getEventById called with id={}", id);
        Event event = eventRepository.findByEventId(id);
        if (event == null) {
            LOG.warn("Event not found: id={}", id);
            throw new NotFoundException("Event with id " + id + " not found.");
        }
        EventDto dto = eventMapper.eventToDto(event);
        LOG.debug("getEventById returning EventDto for id={}", id);
        return dto;
    }

    @Transactional
    @Override
    public void reserveTickets(long userId, long performanceId, int ticketQuantity) {
        LOG.debug("reserveTickets called with userId={}, performanceId={}, ticketQuantity={}", userId, performanceId, ticketQuantity);
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            LOG.warn("Performance not found: id={}", performanceId);
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        // validate ticket quantity: must be > 0
        if (ticketQuantity <= 0) {
            LOG.warn("Invalid ticket quantity: {} for performanceId={}", ticketQuantity, performanceId);
            throw new IllegalArgumentException("ticketQuantity must be > 0");
        }

        if (performance.getAvailableTickets() < ticketQuantity) {
            LOG.warn("Not enough tickets: performanceId={}, available={}, requested={}", performanceId, performance.getAvailableTickets(), ticketQuantity);
            throw new IllegalArgumentException("Not enough available tickets for performance with id " + performanceId + ".");
        }

        performance.setAvailableTickets(performance.getAvailableTickets() - ticketQuantity);
        performanceRepository.save(performance);
        LOG.info("Reserved {} tickets for performanceId={} (remaining={})", ticketQuantity, performanceId, performance.getAvailableTickets());
        cartService.addTicketToCart(userId, performanceId, ticketQuantity);
        LOG.debug("reserveTickets completed for userId={}, performanceId={}, ticketQuantity={}", userId, performanceId, ticketQuantity);
    }

    @Override
    @Transactional
    public List<PerformanceDto> getAllPerformancesByEventId(long eventId) {
        LOG.debug("getAllPerformancesByEventId called with eventId={}", eventId);
        Event event = eventRepository.findByEventId(eventId);
        if (event == null) {
            LOG.warn("Event not found for eventId={}", eventId);
            throw new NotFoundException("Event with id " + eventId + " not found.");
        }

        List<PerformanceDto> result = event.getPerformances()
            .stream()
            .map(eventMapper::performanceToDto)
            .toList();

        LOG.debug("getAllPerformancesByEventId returning {} performances for eventId={}", result.size(), eventId);

        return result;
    }

    @Override
    public PerformanceDto getPerformanceById(long performanceId) {
        LOG.debug("getPerformanceById called with performanceId={}", performanceId);
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            LOG.warn("Performance not found: id={}", performanceId);
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        PerformanceDto dto = eventMapper.performanceToDto(performance);
        LOG.debug("getPerformanceById returning PerformanceDto for performanceId={}", performanceId);
        return dto;
    }
}
