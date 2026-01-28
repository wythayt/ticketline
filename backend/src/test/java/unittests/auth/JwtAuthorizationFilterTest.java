package unittests.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import ticketline.infrastructure.config.properties.SecurityProperties;
import ticketline.infrastructure.security.JwtAuthorizationFilter;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class JwtAuthorizationFilterTest {

    @AfterEach
    void cleanup() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    private SecurityProperties props() {
        SecurityProperties props = mock(SecurityProperties.class);
        when(props.getAuthHeader()).thenReturn("Authorization");
        when(props.getAuthTokenPrefix()).thenReturn("Bearer ");
        when(props.getJwtSecret()).thenReturn("x".repeat(64));
        return props;
    }

    @Test
    void noHeader_passesThrough_without401() throws ServletException, IOException {
        var filter = new JwtAuthorizationFilter(props());
        var req = new MockHttpServletRequest();
        var res = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(req, res, chain);

        // no header => filter does nothing; response remains default 200 and chain executed
        assertThat(res.getStatus()).isEqualTo(200);
        assertThat(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication())
            .isNull();
    }

    @Test
    void wrongPrefix_returns401_withMessage() throws ServletException, IOException {
        var filter = new JwtAuthorizationFilter(props());
        var req = new MockHttpServletRequest();
        var res = new MockHttpServletResponse();

        req.addHeader("Authorization", "Token abc"); // wrong prefix (expects "Bearer ")

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(res.getStatus()).isEqualTo(401);
        assertThat(res.getContentAsString()).containsIgnoringCase("Invalid");
        assertThat(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication())
            .isNull();
    }

    @Test
    void validToken_setsAuthentication_andContinuesChain() throws ServletException, IOException {
        var props = props();
        var secret = props.getJwtSecret().getBytes();
        var key = Keys.hmacShaKeyFor(secret);

        // Build JWT with subject=email and rol=list claim
        String jwt = Jwts.builder()
            .subject("user@example.com")
            .claim("rol", List.of("CUSTOMER", "ADMIN"))
            .signWith(key, Jwts.SIG.HS512)
            .compact();

        var filter = new JwtAuthorizationFilter(props);
        var req = new MockHttpServletRequest();
        var res = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        req.addHeader("Authorization", "Bearer " + jwt);

        filter.doFilter(req, res, chain);

        assertThat(res.getStatus()).isEqualTo(200);
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("user@example.com");
        assertThat(auth.getAuthorities()).extracting("authority")
            .containsExactlyInAnyOrder("CUSTOMER", "ADMIN");
    }

    @Test
    void tokenWithoutSubject_returns401() throws ServletException, IOException {
        var props = props();
        var secret = props.getJwtSecret().getBytes();
        var key = Keys.hmacShaKeyFor(secret);

        // Build JWT with roles but NO subject
        String jwt = Jwts.builder()
            .claim("rol", List.of("CUSTOMER"))
            .signWith(key, Jwts.SIG.HS512)
            .compact();

        var filter = new JwtAuthorizationFilter(props);
        var req = new MockHttpServletRequest();
        var res = new MockHttpServletResponse();

        req.addHeader("Authorization", "Bearer " + jwt);

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(res.getStatus()).isEqualTo(401);
        assertThat(res.getContentAsString()).containsIgnoringCase("Invalid");
        assertThat(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication())
            .isNull();
    }
}
