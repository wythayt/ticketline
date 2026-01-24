package ticketline.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import ticketline.infrastructure.Types.CheckoutStatus;
import ticketline.infrastructure.Types.CheckoutType;

import java.time.LocalDateTime;

/**
 * Represents a checkout session with a limited lifetime.
 * A checkout session is created when a user starts the payment process.
 */
@Entity
@Table
public class CheckoutSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckoutStatus status;

    @Column(nullable = false)
    private double totalPrice;

    @Enumerated(EnumType.STRING)
    private CheckoutType checkoutType;

    private boolean needsAddress = false;

    @OneToOne
    private TicketInfo ticketInfo;


    protected CheckoutSession() {
        // JPA only
    }

    public CheckoutSession(User user,
                           LocalDateTime createdAt,
                           LocalDateTime expiresAt,
                           CheckoutStatus status,
                           double totalPrice,
                           CheckoutType checkoutType) {
        this.user = user;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = status;
        this.totalPrice = totalPrice;
        this.checkoutType = checkoutType;
    }

    public void setTicketInfo(TicketInfo ticketInfo) { this.ticketInfo = ticketInfo; }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public CheckoutStatus getStatus() {
        return status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setStatus(CheckoutStatus status) {
        this.status = status;
    }

    public CheckoutType getCheckoutType() { return checkoutType; }

    public TicketInfo getTicketInfo() { return ticketInfo; }

    public boolean isNeedsAddress() {
        return needsAddress;
    }

    public void setNeedsAddress(boolean needsAddress) {
        this.needsAddress = needsAddress;
    }
}
