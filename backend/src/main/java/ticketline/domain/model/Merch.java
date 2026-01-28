package ticketline.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ticketline.infrastructure.Types.PriceType;

@Table
@Entity
public class Merch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long merchId;

    private  String title;

    private  String description;

    private double price;

    private int quantity;

    private String imageId;

    @Enumerated(EnumType.STRING)
    private PriceType priceType;

    public Long getMerchId() {
        return merchId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getImageId() {
        return imageId;
    }

    public PriceType getPriceType() {
        return priceType;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public void setPriceType(PriceType priceType) {
        this.priceType = priceType;
    }
}

