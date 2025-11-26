package ticketline.application.impl;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.PerformanceDto;
import ticketline.application.CartService;
import ticketline.application.EventService;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.repository.EventRepository;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.infrastructure.exception.NotFoundException;
import ticketline.infrastructure.mapper.EventMapper;

import java.util.stream.Stream;

@Service
public class EventServiceImpl implements EventService {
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
        return eventRepository.findAll().stream().map(eventMapper :: eventToDto);
    }

    @Override
    public EventDto getEventById(long id) throws NotFoundException {
            Event event = eventRepository.findByEventId(id);
            if (event == null) {
                throw new NotFoundException("Event with id " + id + " not found.");
            }
        return eventMapper.eventToDto(event);
    }

    @Transactional
    @Override
    public void reserveTickets(long userId, long performanceId, @NotNull @Positive int ticketQuantity) throws NotFoundException, IllegalArgumentException {
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        if (performance.getAvailableTickets() < ticketQuantity) {
            throw new IllegalArgumentException("Not enough available tickets for performance with id " + performanceId + ".");
        }

        performance.setAvailableTickets(performance.getAvailableTickets() - ticketQuantity);
        performanceRepository.save(performance);
        cartService.addTicketToCart(userId, performanceId, ticketQuantity);
    }

    @Override
    public Stream<PerformanceDto> getAllPerformancesByEventId(long eventId) throws IllegalArgumentException {
        Event event = eventRepository.findByEventId(eventId);
        if (event == null) {
            throw new NotFoundException("Event with id " + eventId + " not found.");
        }

        return event.getPerformances().stream().map(eventMapper :: performanceToDto);
    }

    @Override
    public PerformanceDto getPerformanceById(long performanceId) throws IllegalArgumentException {
        Performance performance = performanceRepository.findByPerformanceId(performanceId);
        if (performance == null) {
            throw new NotFoundException("Performance with id " + performanceId + " not found.");
        }

        return eventMapper.performanceToDto(performance);
    }
}
