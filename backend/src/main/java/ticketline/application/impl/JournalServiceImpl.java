// JournalServiceImpl.java (только методы getAll* переписаны на Page + pageable)
package ticketline.application.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ticketline.api.dto.JournalTicketDto;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.event.EventService;
import ticketline.application.JournalService;
import ticketline.application.MerchService;
import ticketline.application.SeatMapService;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Event;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.SeatmapSeatJpaRepository;
import ticketline.domain.repository.SeatmapSectorJpaRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class JournalServiceImpl implements JournalService {

    private static final Logger LOG = LoggerFactory.getLogger(JournalServiceImpl.class);
    private final JournalMapper journalMapper;
    private final JournalRepository journalRepository;
    private final  UserRepository userRepository;
    private final SeatMapService seatMapService;
    private final InvoiceService invoiceService;
    private final CheckoutSessionRepository checkoutSessionRepository;
    private final MerchService merchService;
    private final SeatmapSeatJpaRepository seatmapSeatJpaRepository;
    private final SeatmapSectorJpaRepository seatmapSectorJpaRepository;
    private final EventService eventService;

    public JournalServiceImpl(
        JournalMapper journalMapper,
        JournalRepository journalRepository,
        UserRepository userRepository,
        SeatMapService seatMapService,
        InvoiceService invoiceService,
        CheckoutSessionRepository checkoutSessionRepository,
        MerchService merchService,
        SeatmapSeatJpaRepository seatmapSeatJpaRepository,
        SeatmapSectorJpaRepository seatmapSectorJpaRepository,
        EventService eventService
    ) {
        this.journalMapper = journalMapper;
        this.journalRepository = journalRepository;
        this.userRepository = userRepository;
        this.seatMapService = seatMapService;
        this.invoiceService = invoiceService;
        this.checkoutSessionRepository = checkoutSessionRepository;
        this.merchService = merchService;
        this.seatmapSeatJpaRepository = seatmapSeatJpaRepository;
        this.seatmapSectorJpaRepository = seatmapSectorJpaRepository;
        this.eventService = eventService;

    }

    @Override
    public void addPurchasedTicketToJournal(long userId, CartItem cartItem, long receiptId) {
        LOG.info("Add purchased ticket to journal userId={} receiptId={} cartItemId={}",
            userId, receiptId, cartItem != null ? cartItem.getCartItemId() : null);
        TicketInfo ticketInfo = journalMapper.cartItemToTicketInfo(cartItem, receiptId);
        ticketInfo.setType(JournalItemType.PURCHASED);
        ticketInfo.setUser(userRepository.findById(userId));
        journalRepository.save(ticketInfo);
        LOG.info("Journal ticket saved id={} userId={}", ticketInfo.getId(), userId);

    }

    @Override
    public Page<JournalTicketDto> getAllPurchasedTickets(long userId, Pageable pageable) {
        LOG.info("Get purchased tickets userId={} page={} size={}", userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> result = journalRepository
            .findAllByUser_IdAndType(userId, JournalItemType.PURCHASED, pageable)
            .map(journalMapper::ticketInfoToDto);
        LOG.info("Get purchased tickets result elements={} totalElements={} userId={}",
            result.getNumberOfElements(), result.getTotalElements(), userId);
        return result;
    }

    @Override
    public Page<JournalTicketDto> getAllCanceledTickets(long userId, Pageable pageable) {
        LOG.info("Get canceled tickets userId={} page={} size={}", userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> result = journalRepository
            .findAllByUser_IdAndType(userId, JournalItemType.CANCELED, pageable)
            .map(journalMapper::ticketInfoToDto);
        LOG.info("Get canceled tickets result elements={} totalElements={} userId={}",
            result.getNumberOfElements(), result.getTotalElements(), userId);
        return result;
    }

    @Override
    public Page<JournalTicketDto> getAllPastTickets(long userId, Pageable pageable) {
        LOG.info("Get past tickets userId={} page={} size={}", userId, pageable.getPageNumber(), pageable.getPageSize());
        Page<JournalTicketDto> result = journalRepository
            .findAllByUser_IdAndType(userId, JournalItemType.PAST, pageable)
            .map(journalMapper::ticketInfoToDto);
        LOG.info("Get past tickets result elements={} totalElements={} userId={}",
            result.getNumberOfElements(), result.getTotalElements(), userId);
        return result;
    }

    @Override
    public Page<JournalTicketDto> getAllReservedTickets(long userId, Pageable pageable) {
        LOG.info("Get reserved tickets userId={} page={} size={}", userId, pageable.getPageNumber(), pageable.getPageSize());
        List<Long> hiddenTicketIds = checkoutSessionRepository.findOpenReservationTicketIdsByUserId(userId);

        Page<JournalTicketDto> result;
        if (hiddenTicketIds == null || hiddenTicketIds.isEmpty()) {
            result = journalRepository
                .findAllByUser_IdAndType(userId, JournalItemType.RESERVATION, pageable)
                .map(journalMapper::ticketInfoToDto);
        } else {
            result = journalRepository
                .findAllByUser_IdAndTypeAndIdNotIn(userId, JournalItemType.RESERVATION, hiddenTicketIds, pageable)
                .map(journalMapper::ticketInfoToDto);
        }

        LOG.info("Get reserved tickets result elements={} totalElements={} userId={}",
            result.getNumberOfElements(), result.getTotalElements(), userId);
        return result;
    }

    @Override
    public long getReceiptId(long ticketId) {
        LOG.info("Get receiptId ticketId={}", ticketId);
        Long receiptId = journalRepository.findReceiptIdById(ticketId);
        return receiptId != null ? receiptId : 0L;
    }

    @Override
    public void cancelTicket(long userId, long ticketId) {
        // unchanged
        TicketInfo ticket = journalRepository.findTicketInfoById(ticketId);

        Performance performance = ticket.getPerformance();
        LocalDate performanceDate = performance.getDate();
        LocalTime performanceTime = performance.getTime();

        LocalDateTime performanceDateTime = LocalDateTime.of(
            performanceDate,
            performanceTime != null ? performanceTime : LocalTime.MIDNIGHT
        );

        if (!performanceDateTime.isAfter(LocalDateTime.now().plusHours(24))) {
            LOG.warn("Cancel ticket failed userId={} ticketId={} - performance too soon", userId, ticketId);
            throw new IllegalArgumentException("Cancellation is only allowed more than 24 hours before performance");
        }

        if(userId != ticket.getUser().getId()) {
            LOG.warn("Cancel ticket failed userId={} ticketId={} - ticket does not belong to user", userId, ticketId);
            throw new IllegalArgumentException("Ticket does not belong to user");
        }

        // Create cancellation invoice
        if (ticket.getReceiptId() > 0) {
            var cancellationInvoice = invoiceService.createCancellationInvoice(ticket.getReceiptId());
            if (cancellationInvoice != null && cancellationInvoice.cancellationInvoiceId() != null) {
                invoiceService.getCancellationInvoicePdf(cancellationInvoice.cancellationInvoiceId());
                ticket.setReceiptId(cancellationInvoice.cancellationInvoiceId());
            }
        } else {
            LOG.warn("Cancel ticket invoice skipped userId={} ticketId={} - missing receipt id", userId, ticketId);
        }

        ticket.setType(JournalItemType.CANCELED);
        journalRepository.save(ticket);

        double total = 0;

        if (ticket.getPerformance().getVenueLayout() == null) {
            throw new IllegalStateException(
                "Venue layout not set for performance " + ticket.getPerformance().getPerformanceId()
            );
        }
        VenueType type = ticket.getPerformance().getVenueLayout().getType();

        switch (type) {
            case STANDING:
                seatMapService.releaseStanding(userId, ticket.getPerformance().getPerformanceId(), ticket.getQuantity());
                Double standingPrice = ticket.getPerformance().getStandingPrice();
                total = standingPrice != null ? standingPrice * ticket.getQuantity() : 0.0;
                break;

            case SEATED:
                for (Long seatId : ticket.getSeatIds()) {
                    seatMapService.releaseSeat(userId, ticket.getPerformance().getPerformanceId(), seatId);
                    double seatPrice = seatmapSeatJpaRepository.findById(seatId)
                        .map(PerformanceSeat::getPrice)
                        .orElse(0.0);
                    total += seatPrice;
                }
                break;

            case SECTOR:
                seatMapService.releaseSector(userId, ticket.getPerformance().getPerformanceId(), ticket.getSectorId(), ticket.getQuantity());
                double sectorPrice = seatmapSectorJpaRepository.findById(ticket.getSectorId())
                    .map(PerformanceSector::getPrice)
                    .orElse(0.0);
                total = sectorPrice * ticket.getQuantity();
                break;
        }

        Event event = performance.getEvent();
        eventService.setPopularityScore(event, event.getPopularityScore() - ticket.getQuantity());
        LOG.info("Ticket canceled userId={} ticketId={}", userId, ticketId);

        merchService.takePointsFromUser(userRepository.findById(userId), Math.toIntExact(Math.round(total * 0.1)));
    }

    @Override
    public void refreshTicketStatuses() {
        // unchanged
        List<TicketInfo> tickets = journalRepository.findTicketInfosByType(JournalItemType.PURCHASED);
        if (tickets == null || tickets.isEmpty()) {
            tickets = journalRepository.findTicketInfosByType(JournalItemType.PAST);
        }
        LOG.info("Refresh ticket statuses candidateCount={}", tickets.size());

        for (TicketInfo ticketInfo : tickets) {
            Performance performance = ticketInfo.getPerformance();
            LocalDate performanceDate = performance.getDate();
            LocalTime performanceTime = performance.getTime();
            LocalDateTime performanceDateTime = LocalDateTime.of(
                performanceDate,
                performanceTime != null ? performanceTime : LocalTime.MIDNIGHT
            );

            if (performanceDateTime.isBefore(LocalDateTime.now())) {
                ticketInfo.setType(JournalItemType.PAST);
                journalRepository.save(ticketInfo);
                LOG.info("Ticket status updated to PAST ticketId={}", ticketInfo.getId());
            }
        }
        LOG.info("Refresh ticket statuses completed");
    }

    @Override
    public void addReservationToJournal(TicketInfo ticketInfo) {
        journalRepository.save(ticketInfo);
    }

    @Override
    public void deleteReservationFromJournal(long ticketInfoId) {
        journalRepository.deleteById(ticketInfoId);
    }

    @Override
    public TicketInfo getTicketInfo(long ticketId) {
        return journalRepository.findTicketInfoById(ticketId);
    }
}
