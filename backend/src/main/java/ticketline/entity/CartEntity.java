package ticketline.entity;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "cart_table")
@Entity
public class CartEntity {

    // Hibernate requirement
    public CartEntity() {}

    public CartEntity(List<CartItemEntity> cartItems, UserEntity user) {
        this.cartItems = cartItems;
        this.user = user;
        this.createdAt = LocalDate.now();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //ID is generated on the database side.
    private Long cartId;

    //If cart is deleted, all associated items will be deleted.
    //If cartItem is deleted, it will be deleted from cartItems list.
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemEntity> cartItems = new ArrayList<>();;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @PastOrPresent
    private LocalDate createdAt;

    public Long getCartId() {
        return cartId;
    }

    public List<CartItemEntity> getCartItems() {
        return cartItems;
    }

    public UserEntity getUser() {
        return user;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }


}
