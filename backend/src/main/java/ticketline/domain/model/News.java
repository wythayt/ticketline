package ticketline.domain.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * News entity persisted in the database.
 */
@Entity
@Table(name = "news")
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "publication_date", nullable = false)
    private OffsetDateTime publicationDate = OffsetDateTime.now();

    @Column(nullable = false, length = 512)
    private String summary;

    @Column(name = "full_text", nullable = false, columnDefinition = "TEXT")
    private String fullText;

    public News() {
        // JPA
    }

    public News(String title,
                String imageUrl,
                OffsetDateTime publicationDate,
                String summary,
                String fullText) {

        this.title = title;
        this.imageUrl = imageUrl;
        this.publicationDate = publicationDate;
        this.summary = summary;
        this.fullText = fullText;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public OffsetDateTime getPublicationDate() {
        return publicationDate;
    }

    public String getSummary() {
        return summary;
    }

    public String getFullText() {
        return fullText;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public void setFullText(String fullText) {
        this.fullText = fullText;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}

