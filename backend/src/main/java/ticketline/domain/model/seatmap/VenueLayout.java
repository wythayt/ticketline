package ticketline.domain.model.seatmap;

import jakarta.persistence.*;
import ticketline.infrastructure.Types.VenueType;

@Entity
@Table(name = "venue_layout")
public class VenueLayout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long layoutId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VenueType type;

    // Getters / Setters
}
