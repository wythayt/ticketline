package ticketline.api.dto.auth;

public class ResetTokenRemainingResponseDto {

    private long remainingSeconds;

    public ResetTokenRemainingResponseDto() {
    }

    public ResetTokenRemainingResponseDto(long remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public void setRemainingSeconds(long remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }
}
