package ticketline.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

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

    private boolean unavailable;

    @Positive
    private int quantity;

    public Long getCartItemId() {
        return cartItemId;
    }

    public Cart getCart() {
        return cart;
    }

    public Performance getPerformance() {
        return performance;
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
