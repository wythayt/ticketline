package ticketline.domain.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Persisted read status for a news item and user.
 */
@Entity
@Table(
    name = "news_user_status",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_news_user_status_news_user",
        columnNames = {"news_id", "user_email"}
    )
)
public class NewsUserStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "news_id", nullable = false)
    private Long newsId;

    @Column(name = "user_email", nullable = false, length = 320)
    private String userEmail;

    @Column(name = "read_at", nullable = false)
    private OffsetDateTime readAt;

    protected NewsUserStatus() {
        // JPA
    }

    public NewsUserStatus(Long newsId, String userEmail, OffsetDateTime readAt) {
        this.newsId = newsId;
        this.userEmail = userEmail;
        this.readAt = readAt;
    }

    public Long getId() {
        return id;
    }

    public Long getNewsId() {
        return newsId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public OffsetDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(OffsetDateTime readAt) {
        this.readAt = readAt;
    }
}
