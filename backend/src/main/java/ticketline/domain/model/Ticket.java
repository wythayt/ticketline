package ticketline.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import ticketline.infrastructure.Types.VenueType;

import java.time.Instant;

/**
 * Represents a ticket for a specific performance.
 *
 * A ticket is created after a successful checkout/payment.
 * Tickets are always associated with a user and an order (checkout session).
 */
@Entity
@Table
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;

    @NotNull
    @Column(nullable = false, unique = true)
    private String ticketNumber;

    @NotNull
    @Column(nullable = false)
    private Long performanceId;

    @NotNull
    @Column(nullable = false)
    private Long eventId;

    @NotNull
    @Column(nullable = false)
    private Long userId;

    /**
     * "Order" in this project is the CheckoutSession id.
     */
    @NotNull
    @Column(nullable = false)
    private Long orderId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VenueType venueType;

    @Column
    private String sectorName;

    @Column
    private Integer rowNumber;

    @Column
    private Integer seatNumber;

    @PositiveOrZero
    @Column(nullable = false)
    private double price;

    @NotNull
    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean isCancelled = false;

    // ---- getters

    public Long getTicketId() { return ticketId; }
    public String getTicketNumber() { return ticketNumber; }
    public Long getPerformanceId() { return performanceId; }
    public Long getEventId() { return eventId; }
    public Long getUserId() { return userId; }
    public Long getOrderId() { return orderId; }
    public VenueType getVenueType() { return venueType; }
    public String getSectorName() { return sectorName; }
    public Integer getRowNumber() { return rowNumber; }
    public Integer getSeatNumber() { return seatNumber; }
    public double getPrice() { return price; }
    public Instant getCreatedAt() { return createdAt; }

    public boolean isCancelled() { return isCancelled; } // standard boolean getter

    // ---- setters

    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }
    public void setPerformanceId(Long performanceId) { this.performanceId = performanceId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public void setVenueType(VenueType venueType) { this.venueType = venueType; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }
    public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public void setPrice(double price) { this.price = price; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setCancelled(boolean cancelled) { isCancelled = cancelled; } // clearer naming
}
