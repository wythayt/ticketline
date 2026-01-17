package ticketline.domain.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public CartItem(Cart cart, Merch merch, int quantity){
        this.cart = cart;
        this.merch = merch;
        this.quantity = quantity;
        this.unavailable = false;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    @ManyToOne(optional = false)
    @JoinColumn
    private Cart cart;

    @ManyToOne(optional = true)
    @JoinColumn(nullable = true)
    private Performance performance;

    /** NEW: for SECTOR selection */
    private Long sectorId;

    /** NEW: for SEATED selected seats */
    @ElementCollection
    private List<Long> seatIds;

    /** categories with quantities for SECTOR */
    @ElementCollection
    @CollectionTable(name = "cart_item_category", joinColumns = @JoinColumn(name = "cart_item_id"))
    @MapKeyColumn(name = "category")
    @Column(name = "quantity")
    private Map<String, Integer> categories = new HashMap<>();

    /** for SECTOR and STANDING */
    private boolean unavailable;

    @Positive
    private int quantity;

    @ManyToOne
    private Merch merch;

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

    public Merch getMerch() {return  merch;}

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public Map<String, Integer> getCategories() {
        return categories;
    }

    public void setCategories(Map<String, Integer> categories) {
        this.categories = categories;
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

    public void setMerch(Merch merch) {
        this.merch = merch;
    }
}
