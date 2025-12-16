package ticketline.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import ticketline.application.security.AuthenticatedUser;
import ticketline.application.security.CurrentUserProvider;

import java.util.List;
import java.util.Map;

@Component
public class JwtCurrentUserProvider implements CurrentUserProvider {
    private final JwtTokenizer jwtTokenizer;

    public JwtCurrentUserProvider(JwtTokenizer jwtTokenizer) {
        this.jwtTokenizer = jwtTokenizer;
    }

    @Override
    public AuthenticatedUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || !(auth.getCredentials() instanceof String token)) {
            throw new IllegalStateException("No authenticated user present");
        }

        Map<String, Object> claims = jwtTokenizer.parse(token);

        String email = (String) claims.get("email");
        if (email == null || email.isBlank()) {
            Object sub = claims.get("sub");
            if (sub instanceof String s && !s.isBlank()) {
                email = s;
            } else {
                Object principal = auth.getPrincipal();
                if (principal instanceof String p && !p.isBlank()) {
                    email = p;
                }
            }
        }

        @SuppressWarnings("unchecked")
        List<String> roles =
            (List<String>) claims.getOrDefault("roles",
                claims.getOrDefault("rol", List.of()));

        Integer tokenVersion = null;
        Object ver = claims.containsKey("tokenVersion") ? claims.get("tokenVersion") : claims.get("ver");
        if (ver instanceof Number n) tokenVersion = n.intValue();

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Authenticated token contains no email/subject");
        }

        return new AuthenticatedUser(email, roles, tokenVersion);
    }

}
