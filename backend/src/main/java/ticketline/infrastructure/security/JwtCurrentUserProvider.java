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
        List<String> roles = (List<String>) claims.get("roles");
        Integer tokenVersion = (Integer) claims.get("tokenVersion");

        return new AuthenticatedUser(email, roles, tokenVersion);
    }
}
