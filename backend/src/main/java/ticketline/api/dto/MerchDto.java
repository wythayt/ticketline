package ticketline.api.dto;

public class MerchDto {
    private long id;
    private String title;
    private String description;
    private double price;
    private int quantity;
    private String imageId;
    private String priceType;

    public long getId() {
        return id;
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

    public String getPriceType() {
        return priceType;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setId(long id) {
        this.id = id;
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

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }
}
