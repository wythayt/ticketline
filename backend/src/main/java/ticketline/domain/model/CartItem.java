package ticketline.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

import java.util.List;

@Table
@Entity
public class CartItem {

    public CartItem() {}

    public CartItem(Cart cart, Performance performance, int quantity) {
        this.cart = cart;
        this.performance = performance;
        this.quantity = quantity;
        this.unavailable = false;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    @ManyToOne(optional = false)
    @JoinColumn
    private Cart cart;

    @ManyToOne(optional = false)
    @JoinColumn
    private Performance performance;

    /** NEW: for SECTOR selection */
    private Long sectorId;

    /** NEW: for SEATED selected seats */
    @ElementCollection
    private List<Long> seatIds;

    /** for SECTOR and STANDING */
    private boolean unavailable;

    @Positive
    private int quantity;

    public Long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public Long getSectorId() {
        return sectorId;
    }

    public void setSectorId(Long sectorId) {
        this.sectorId = sectorId;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void unavailable(boolean unavailable) {
        this.unavailable = unavailable;
    }

    public boolean isUnavailable() {
        return unavailable;


    }
}
