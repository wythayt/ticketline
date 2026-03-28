package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.TicketInfo;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.List;

@Repository
public interface JournalRepository extends JpaRepository<TicketInfo, Long> {
    List<TicketInfo> findAllByUser_IdAndType(Long userId, JournalItemType type);

    @Query("select t.receiptId from TicketInfo t where t.id = :id")
    Long findReceiptIdById(@Param("id") Long id);

    List<TicketInfo> findTicketInfosByType(JournalItemType journalItemType);

    TicketInfo findTicketInfoById(Long id);
}
