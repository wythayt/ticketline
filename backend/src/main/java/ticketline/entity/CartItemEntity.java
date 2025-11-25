package ticketline.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

@Table(name = "cart_item_table")
@Entity
public class CartItemEntity {

    public  CartItemEntity() {}

    public CartItemEntity(CartEntity cart, PerformanceEntity performance, int quantity) {
        this.cart = cart;
        this.performance = performance;
        this.quantity = quantity;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cart_id")
    private CartEntity cart;

    @ManyToOne(optional = false)
    @JoinColumn(name = "performance_id")
    private PerformanceEntity performance;

    @Positive
    private int quantity;

    public Long getCartItemId() {
        return cartItemId;
    }

    public CartEntity getCart() {
        return cart;
    }

    public PerformanceEntity getPerformance() {
        return performance;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
