package ticketline.api.dto.unlock;

import java.time.OffsetDateTime;

public class UnlockRequestDto {

    private Long id;
    private Long userId;
    private String email;
    private UnlockRequestStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime resolvedAt;
    private String resolvedBy;

    private String userLockReason;
    private OffsetDateTime userLockTimestamp;
    private OffsetDateTime userLastLoginAt;
    private OffsetDateTime userCreatedAt;
    private OffsetDateTime userUpdatedAt;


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
        this.email = email;
    }

    public UnlockRequestStatus getStatus() {
        return status;
    }

    public void setStatus(UnlockRequestStatus status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(OffsetDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public String getUserLockReason() {
        return userLockReason;
    }

    public void setUserLockReason(String userLockReason) {
        this.userLockReason = userLockReason;
    }

    public OffsetDateTime getUserLockTimestamp() {
        return userLockTimestamp;
    }

    public void setUserLockTimestamp(OffsetDateTime userLockTimestamp) {
        this.userLockTimestamp = userLockTimestamp;
    }

    public OffsetDateTime getUserLastLoginAt() {
        return userLastLoginAt;
    }

    public void setUserLastLoginAt(OffsetDateTime userLastLoginAt) {
        this.userLastLoginAt = userLastLoginAt;
    }

    public OffsetDateTime getUserCreatedAt() {
        return userCreatedAt;
    }

    public void setUserCreatedAt(OffsetDateTime userCreatedAt) {
        this.userCreatedAt = userCreatedAt;
    }

    public OffsetDateTime getUserUpdatedAt() {
        return userUpdatedAt;
    }

    public void setUserUpdatedAt(OffsetDateTime userUpdatedAt) {
        this.userUpdatedAt = userUpdatedAt;
    }
}
