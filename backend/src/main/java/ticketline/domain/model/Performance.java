package ticketline.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ticketline.domain.model.seatmap.VenueLayout;

import java.time.LocalDate;
import java.time.LocalTime;


@Table
@Entity
public class Performance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long performanceId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    private LocalDate date;

    private LocalTime time;

    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_layout_id", nullable = false)
    private VenueLayout venueLayout; // NEW ─ FK to layout

    private String city;

    private String venue;

    private Double standingPrice;

    @jakarta.persistence.Column(name = "standing_availability", nullable = true)
    private Integer standingAvailability;

    public Long getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(Long performanceId) {
        this.performanceId = performanceId;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public VenueLayout getVenueLayout() {
        return venueLayout;
    }

    public void setVenueLayout(VenueLayout venueLayout) {
        this.venueLayout = venueLayout;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public Integer getStandingAvailability() {
        return standingAvailability;
    }

    @Positive
    public Double getStandingPrice() {
        return standingPrice;
    }

    public void setStandingPrice(Double standingPrice) {
        this.standingPrice = standingPrice;
    }

    public void setStandingAvailability(Integer standingAvailability) {
        this.standingAvailability = standingAvailability;
    }
}
