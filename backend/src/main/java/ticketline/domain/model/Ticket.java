package ticketline.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ticketline.infrastructure.Types.VenueType;

import java.time.Instant;

/**
 * Represents a ticket for a specific performance.
 *
 * A ticket is created when a customer purchases or reserves a seat
 * or sector for a performance. A ticket may be cancelled before the
 * performance starts, making the seat available again.
 *
 * A ticket can optionally be linked to an invoice once the purchase
 * is completed.
 */
@Entity
@Table
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId; // for the database

    @NotNull
    @Column(nullable = false, unique = true)
    private String ticketNumber; // public ticket reference

    @NotNull
    @Column(nullable = false)
    private Long performanceId; // FK to Performance

    @NotNull
    @Column(nullable = false)
    private Long eventId; // FK to Event

    @NotNull
    @Column(nullable = false)
    private Long userId;

    @NotNull
    @Column(nullable = false)
    private Long orderId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VenueType venueType; // SEATED, SECTOR, STANDING

    @Column
    private String sectorName; // for SECTOR / STANDING

    @Column
    private Integer rowNumber; // for SEATED

    @Column
    private Integer seatNumber; // for SEATED

    @Positive
    @Column(nullable = false)
    private double price;

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean isCancelled = false;

    public Long getTicketId() {
        return ticketId;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public Long getPerformanceId() {
        return performanceId;
    }

    public Long getEventId() {
        return eventId;
    }

    public VenueType getVenueType() {
        return venueType;
    }

    public String getSectorName() {
        return sectorName;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public double getPrice() {
        return price;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean getIsCancelled() {
        return isCancelled;
    }

    public Long getUserId() { return userId; }
    public Long getOrderId() { return orderId; }


    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public void setPerformanceId(Long performanceId) {
        this.performanceId = performanceId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setVenueType(VenueType venueType) {
        this.venueType = venueType;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setIsCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }

    public void setUserId(Long userId) { this.userId = userId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

}