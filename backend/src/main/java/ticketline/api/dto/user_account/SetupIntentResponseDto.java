package ticketline.api.dto.user_account;

public class SetupIntentResponseDto {

    private String clientSecret;

    public SetupIntentResponseDto(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getClientSecret() {
        return clientSecret;
    }
}
