package ticketline.domain.model.seatmap;

import jakarta.persistence.*;
import ticketline.domain.model.Performance;

@Entity
@Table(name = "performance_sector")
public class PerformanceSector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "performance_id")
    private Performance performance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sector_id")
    private VenueSector sector;

    private int available;
    private double price;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    public VenueSector getSector() {
        return sector;
    }

    public void setSector(VenueSector sector) {
        this.sector = sector;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
