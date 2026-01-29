package ticketline.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.TicketInfo;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.Collection;
import java.util.List;

@Repository
public interface JournalRepository extends JpaRepository<TicketInfo, Long> {

    /**
     * Retrieve all journal tickets for a user by type.
     *
     * @param userId id of the user
     * @param type journal item type
     * @return list of matching ticket info entries
     */
    List<TicketInfo> findAllByUser_IdAndType(Long userId, JournalItemType type);

    /**
     * Retrieve paged journal tickets for a user by type.
     *
     * @param userId id of the user
     * @param type journal item type
     * @param pageable paging information
     * @return page of matching ticket info entries
     */
    Page<TicketInfo> findAllByUser_IdAndType(Long userId, JournalItemType type, Pageable pageable);

    /**
     * Retrieve paged journal tickets for a user by type excluding specific ticket ids.
     *
     * @param userId id of the user
     * @param type journal item type
     * @param ids ids to exclude
     * @param pageable paging information
     * @return page of matching ticket info entries
     */
    Page<TicketInfo> findAllByUser_IdAndTypeAndIdNotIn(Long userId,
                                                       JournalItemType type,
                                                       Collection<Long> ids,
                                                       Pageable pageable);

    /**
     * Retrieve receipt id for a specific journal ticket.
     *
     * @param id ticket id
     * @return receipt id
     */
    @Query("select t.receiptId from TicketInfo t where t.id = :id")
    Long findReceiptIdById(@Param("id") Long id);

    /**
     * Retrieve ticket infos by journal type.
     *
     * @param journalItemType journal item type
     * @return list of ticket info entries
     */
    List<TicketInfo> findTicketInfosByType(JournalItemType journalItemType);

    /**
     * Retrieve ticket info by id.
     *
     * @param id ticket id
     * @return ticket info
     */
    TicketInfo findTicketInfoById(Long id);
}
