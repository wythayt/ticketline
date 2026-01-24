package ticketline.domain.model;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table
@Entity
public class Cart {

    public Cart(User user) {
        this.user = user;
        this.createdAt = LocalDateTime.now();
    }

    // Hibernate requirement
    public Cart() {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //ID is generated on the database side.
    private Long cartId;

    //If cart is deleted, all associated items will be deleted.
    //If cartItem is deleted, it will be deleted from cartItems list.
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    @OneToOne(optional = false)
    @JoinColumn
    private User user;

    @PastOrPresent
    private LocalDateTime createdAt;

    @Column(name = "reward_points_discount", nullable = false, columnDefinition = "integer default 0")
    private int rewardPointsDiscount = 0;

    public Long getCartId() {
        return cartId;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getRewardPointsDiscount() {
        return rewardPointsDiscount;
    }

    public void setRewardPointsDiscount(int rewardPointsDiscount) {
        this.rewardPointsDiscount = rewardPointsDiscount;
    }

}
