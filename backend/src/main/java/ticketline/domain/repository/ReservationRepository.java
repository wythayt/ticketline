package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.Reservation;
import ticketline.domain.model.TicketInfo;
import ticketline.domain.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Reservation findReservationByTicketInfo(TicketInfo ticketInfo);

    @Query("""
    select r
    from Reservation r
    join r.ticketInfo ti
    join ti.performance p
    where (
        :startDate = :endDate
        and p.date = :startDate
        and p.time >= :startTime
        and p.time < :endTime
    ) or (
        :startDate <> :endDate
        and (
            (p.date = :startDate and p.time >= :startTime)
            or (p.date = :endDate and p.time < :endTime)
            or (p.date > :startDate and p.date < :endDate)
        )
    )
""")
    List<Reservation> findReservationsByPerformanceDateTimeBetween(
        @Param("startDate") LocalDate startDate,
        @Param("startTime") LocalTime startTime,
        @Param("endDate") LocalDate endDate,
        @Param("endTime") LocalTime endTime
    );

    @Query("""
    select coalesce(sum(ti.quantity), 0)
    from Reservation r
    join r.ticketInfo ti
    where r.user.id = :userId
      and ti.type = ticketline.infrastructure.Types.JournalItemType.RESERVATION
      and not exists (
        select 1
        from CheckoutSession cs
        where cs.ticketInfo = ti
          and cs.status = ticketline.infrastructure.Types.CheckoutStatus.OPEN
          and cs.checkoutType = ticketline.infrastructure.Types.CheckoutType.RESERVATION
      )
""")
    int countReservationsByUserId(@Param("userId") Long userId);

    List<Reservation> findAllByUser(User user);


}
