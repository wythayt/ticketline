package ticketline.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Table
@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @ManyToOne
    private User user;

    @ManyToOne
    private TicketInfo ticketInfo;

    LocalDateTime expiredAt;


    public Long getReservationId() {
        return reservationId;
    }

    public User getUser() {
        return user;
    }

    public TicketInfo getTicketInfo() {
        return ticketInfo;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setTicketInfo(TicketInfo ticketInfo) {
        this.ticketInfo = ticketInfo;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }
}
