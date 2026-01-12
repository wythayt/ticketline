package ticketline.application.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.api.dto.JournalTicketDto;
import ticketline.api.mapper.JournalMapper;
import ticketline.application.JournalService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.repository.JournalRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.List;

@Service
public class JournalServiceImpl implements JournalService {

    private static final Logger LOG = LoggerFactory.getLogger(JournalServiceImpl.class);
    private final JournalMapper journalMapper;
    private final JournalRepository journalRepository;
    private final  UserRepository userRepository;

    public JournalServiceImpl(
        JournalMapper journalMapper,
        JournalRepository journalRepository,
        UserRepository userRepository
    ) {
        this.journalMapper = journalMapper;
        this.journalRepository = journalRepository;
        this.userRepository = userRepository;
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
        LOG.info("Get canceled tickets userId={} (not implemented)", userId);
        return List.of();
    }

    @Override
    public long getReceiptId(long ticketId) {
        LOG.info("Get receiptId ticketId={}", ticketId);
        Long receiptId = journalRepository.findReceiptIdById(ticketId);
        return receiptId != null ? receiptId : 0L;
    }

    @Override
    public void refreshTicketStatuses() {
        List<TicketInfo> tickets = journalRepository.findTicketInfosByType(JournalItemType.PAST);
        LOG.info("Refresh ticket statuses candidateCount={}", tickets.size());

        for (TicketInfo ticketInfo : tickets) {
            if (ticketInfo.getPerformance().getDate().isBefore(java.time.LocalDate.now())) {
                ticketInfo.setType(JournalItemType.PAST);
                journalRepository.save(ticketInfo);
            }
        }
        LOG.info("Refresh ticket statuses completed");
    }

}
