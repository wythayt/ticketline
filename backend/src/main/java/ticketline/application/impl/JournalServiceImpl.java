package ticketline.application.impl;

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

    private final JournalMapper journalMapper;
    private final JournalRepository journalRepository;

    public JournalServiceImpl(
        JournalMapper journalMapper,
        JournalRepository journalRepository
    ) {
        this.journalMapper = journalMapper;
        this.journalRepository = journalRepository;
    }

    @Override
    public void addPurchasedTicketToJournal(long userId, CartItem cartItem, long receiptId) {
        TicketInfo ticketInfo = journalMapper.cartItemToTicketInfo(cartItem, receiptId);
        ticketInfo.setType(JournalItemType.PURCHASED);
        journalRepository.save(ticketInfo);

    }

    @Override
    public List<JournalTicketDto> getAllPurchasedTickets(long userId) {
        return journalRepository.findAllByUser_IdAndType(userId, JournalItemType.PURCHASED).stream()
            .map(journalMapper::ticketInfoToDto)
            .toList();
    }

    @Override
    public List<JournalTicketDto> getAllCanceledTickets(long userId) {
        return List.of();
    }

    @Override
    public long getReceiptId(long ticketId) {
        return journalRepository.findTicketInfoById(ticketId);
    }

    @Override
    public void refreshTicketStatuses() {
        List<TicketInfo> tickets = journalRepository.findTicketInfosByType(JournalItemType.PAST);

        for (TicketInfo ticketInfo : tickets) {
            if (ticketInfo.getPerformance().getDate().isBefore(java.time.LocalDate.now())) {
                ticketInfo.setType(JournalItemType.PAST);
                journalRepository.save(ticketInfo);
            }
        }
    }

}
