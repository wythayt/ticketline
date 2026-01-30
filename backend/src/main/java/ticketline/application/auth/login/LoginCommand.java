package ticketline.application.auth.login;

public record LoginCommand(String email, char[] password, LoginClient client) {
    public LoginCommand(String email, char[] password) {
        this(email, password, null);
    }
}
