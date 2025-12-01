package ticketline.infrastructure.security.registration;

public interface PasswordHasher {
    String hash(CharSequence raw);

    boolean matches(CharSequence raw, String hash);
}
