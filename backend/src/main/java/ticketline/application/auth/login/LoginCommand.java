package ticketline.application.auth.login;

public record LoginCommand(String email, char[] password) {
}
