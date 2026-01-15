package ticketline.application.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.api.dto.JournalTicketDto;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.JournalService;
import ticketline.application.SeatMapService;
import ticketline.application.invoice.InvoiceService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Performance;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.repository.CheckoutSessionRepository;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;
import ticketline.infrastructure.Types.VenueType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JournalServiceImpl implements JournalService {

    private static final Logger LOG = LoggerFactory.getLogger(JournalServiceImpl.class);
    private final JournalMapper journalMapper;
    private final JournalRepository journalRepository;
    private final  UserRepository userRepository;
    private final SeatMapService seatMapService;
    private final InvoiceService invoiceService;
    private final CheckoutSessionRepository checkoutSessionRepository;

    public JournalServiceImpl(
        JournalMapper journalMapper,
        JournalRepository journalRepository,
        UserRepository userRepository,
        SeatMapService seatMapService,
        InvoiceService invoiceService,
        CheckoutSessionRepository checkoutSessionRepository
    ) {
        this.journalMapper = journalMapper;
        this.journalRepository = journalRepository;
        this.userRepository = userRepository;
        this.seatMapService = seatMapService;
        this.invoiceService = invoiceService;
        this.checkoutSessionRepository = checkoutSessionRepository;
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
    public List<JournalTicketDto> getAllPurchasedTickets(long userId) {
        LOG.info("Get purchased tickets userId={}", userId);
        List<JournalTicketDto> result = journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PURCHASED).stream()
            .map(journalMapper::ticketInfoToDto)
            .toList();
        LOG.info("Get purchased tickets result count={} userId={}", result.size(), userId);
        return result;
    }

    @Override
    public List<JournalTicketDto> getAllCanceledTickets(long userId) {
        LOG.info("Get canceled tickets userId={}", userId);
        List<JournalTicketDto> result = journalRepository.findAllByUser_IdAndType(userId, JournalItemType.CANCELED).stream()
            .map(journalMapper::ticketInfoToDto)
            .toList();
        LOG.info("Get canceled tickets result count={} userId={}", result.size(), userId);
        return result;
    }

    @Override
    public List<JournalTicketDto> getAllPastTickets(long userId) {
        LOG.info("Get past tickets userId={}", userId);
        List<JournalTicketDto> result = journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PAST).stream()
            .map(journalMapper::ticketInfoToDto)
            .toList();
        LOG.info("Get past tickets result count={} userId={}", result.size(), userId);
        return result;
    }

    @Override
    public List<JournalTicketDto> getAllReservedTickets(long userId) {
        LOG.info("Get reserved tickets userId={}", userId);
        List<Long> hiddenTicketIds = checkoutSessionRepository.findOpenReservationTicketIdsByUserId(userId);
        Set<Long> hiddenSet = new HashSet<>(hiddenTicketIds);
        List<JournalTicketDto> result = journalRepository.findAllByUser_IdAndType(userId, JournalItemType.RESERVATION).stream()
            .filter(ticketInfo -> !hiddenSet.contains(ticketInfo.getId()))
            .map(journalMapper::ticketInfoToDto)
            .toList();
        LOG.info("Get reserved tickets result count={} userId={}", result.size(), userId);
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

        VenueType type = ticket.getPerformance().getVenueLayout().getType();

        switch (type) {
            case STANDING:
                seatMapService.releaseStanding(userId, ticket.getPerformance().getPerformanceId(), ticket.getQuantity());
                break;

            case SEATED:
                for (Long seatId : ticket.getSeatIds()) {
                    seatMapService.releaseSeat(userId, ticket.getPerformance().getPerformanceId(), seatId);
                }
                break;

            case SECTOR:
                seatMapService.releaseSector(userId, ticket.getPerformance().getPerformanceId(), ticket.getSectorId(), ticket.getQuantity());
                break;
        }

        LOG.info("Ticket canceled userId={} ticketId={}", userId, ticketId);
    }

    @Override
    public void refreshTicketStatuses() {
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
