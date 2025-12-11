package ticketline.domain.model.seatmap;

import jakarta.persistence.*;
import ticketline.domain.model.Performance;

@Entity
@Table(name = "performance_seat")
public class PerformanceSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long performanceSeatId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "performance_id")
    private Performance performance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seat_id")
    private VenueSeat seat;

    private boolean booked;

    private double price;

    public Long getPerformanceSeatId() {
        return performanceSeatId;
    }

    public void setPerformanceSeatId(Long performanceSeatId) {
        this.performanceSeatId = performanceSeatId;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public VenueSeat getSeat() {
        return seat;
    }

    public void setSeat(VenueSeat seat) {
        this.seat = seat;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

}

