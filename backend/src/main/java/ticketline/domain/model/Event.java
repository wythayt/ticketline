package ticketline.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

@Table
@Entity
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Performance> performances;

    @Size(min = 1, max = 150)
    private String title;

    @Size(max = 300)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 40, nullable = false)
    private EventCategory category;

    //duration in minutes
    @Positive @NotNull
    private int duration;

    @Size(min = 1, max = 100)
    private String organizationName;

    private String image;

    @Column(name = "popularity_score", nullable = false, columnDefinition = "integer default 0")
    private int popularityScore;

    public Long getEventId() {
        return eventId;
    }

    public List<Performance> getPerformances() {
        return performances;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public EventCategory getCategory() {
        return category;
    }

    public int getDuration() {
        return duration;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getImage() {
        return image;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public int getPopularityScore() {
        return popularityScore;
    }

    public void setPopularityScore(int popularityScore) {
        this.popularityScore = popularityScore;
    }
}
