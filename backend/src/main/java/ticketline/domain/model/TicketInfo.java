package ticketline.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import ticketline.infrastructure.Types.JournalItemType;

import java.util.List;

@Entity
@Table
public class TicketInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Performance performance;

    @ManyToOne
    private User user;

    @Enumerated(EnumType.STRING)
    private JournalItemType type;

    private int quantity;

    private List<Long> seatIds;

    private long sectorId;

    private long receiptId;

    private Double reservationPrice;

    public Performance getPerformance() {
        return performance;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public JournalItemType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public long getSectorId() {
        return sectorId;
    }

    public long getReceiptId() {
        return receiptId;
    }

    public double getReservationPrice() { return reservationPrice; }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setType(JournalItemType type) {
        this.type = type;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public void setSectorId(long sectorId) {
        this.sectorId = sectorId;
    }

    public void setReceiptId(long receiptId) {
        this.receiptId = receiptId;
    }

    public  void setReservationPrice(double reservationPrice) {this.reservationPrice = reservationPrice;}
}
