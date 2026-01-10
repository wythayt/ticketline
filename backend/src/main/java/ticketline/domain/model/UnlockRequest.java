package ticketline.domain.model;

import jakarta.persistence.*;
import ticketline.api.dto.unlock.UnlockRequestStatus;

import java.time.OffsetDateTime;

@Entity
@Table(
    name = "unlock_request",
    indexes = {
        @Index(name = "idx_unlock_request_user", columnList = "user_id"),
        @Index(name = "idx_unlock_request_status", columnList = "status")
    })
public class UnlockRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnlockRequestStatus status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @Column(name = "resolved_by")
    private String resolvedBy;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;}

    public UnlockRequestStatus getStatus() {
        return status;}

    public void setStatus(UnlockRequestStatus status) {
        this.status = status;}

    public OffsetDateTime getCreatedAt() {
        return createdAt;}

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;}

    public OffsetDateTime getResolvedAt() {
        return resolvedAt;}

    public void setResolvedAt(OffsetDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;}

    public String getResolvedBy() {
        return resolvedBy;}

    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;}
}
