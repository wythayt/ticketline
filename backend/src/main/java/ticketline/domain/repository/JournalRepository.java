package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.TicketInfo;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.List;

public interface JournalRepository extends JpaRepository<TicketInfo, Long> {
    List<TicketInfo> findAllByUser_IdAndType(Long userId, JournalItemType type);

    long findTicketInfoById(Long id);

  List<TicketInfo> findTicketInfosByType(JournalItemType journalItemType);
}
