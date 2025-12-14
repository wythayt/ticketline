package ticketline.domain.model.seatmap;

import jakarta.persistence.*;

@Entity
@Table(name = "venue_sector")
public class VenueSector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sectorId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "layout_id")
    private VenueLayout layout;

    private String name;
    private String category;
    private int capacity;

    public Long getSectorId() {
        return sectorId;
    }

    public void setSectorId(Long sectorId) {
        this.sectorId = sectorId;
    }

    public VenueLayout getLayout() {
        return layout;
    }

    public void setLayout(VenueLayout layout) {
        this.layout = layout;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
