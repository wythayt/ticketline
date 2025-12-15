package ticketline.domain.model.seatmap;

import jakarta.persistence.*;

@Entity
@Table(name = "venue_seat")
public class VenueSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seatId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "layout_id")
    private VenueLayout layout;

    @Column(name = "seat_row")
    private int row;
    private int seatNumber;

    @Column(nullable = false)
    private String category;

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public VenueLayout getLayout() {
        return layout;
    }

    public void setLayout(VenueLayout layout) {
        this.layout = layout;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

}
