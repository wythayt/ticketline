package ticketline.application.security;

public interface CurrentUserProvider {
    AuthenticatedUser get();
}
