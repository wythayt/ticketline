package unittests.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import ticketline.infrastructure.config.properties.SecurityProperties;
import ticketline.infrastructure.security.JwtTokenizer;

import javax.crypto.SecretKey;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JwtTokenizerTest {

    @Test
    void token_containsSubjectRolesAndVersion() {
        SecurityProperties props = mock(SecurityProperties.class);
        when(props.getJwtSecret()).thenReturn("x".repeat(64));
        when(props.getJwtType()).thenReturn("JWT");
        when(props.getJwtIssuer()).thenReturn("issuer");
        when(props.getJwtAudience()).thenReturn("aud");
        when(props.getJwtExpirationTime()).thenReturn(3600000L);
        when(props.getAuthTokenPrefix()).thenReturn("Bearer ");

        JwtTokenizer tokenizer = new JwtTokenizer(props);

        String token = tokenizer.getAuthToken("user@example.com", List.of("CUSTOMER"), 2);
        assertThat(token).startsWith("Bearer ");

        String raw = token.substring("Bearer ".length());
        SecretKey key = Keys.hmacShaKeyFor(props.getJwtSecret().getBytes());
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(raw).getPayload();

        assertThat(claims.getSubject()).isEqualTo("user@example.com");
        assertThat((List<String>) claims.get("rol")).containsExactly("CUSTOMER");
        assertThat(claims.<Integer>get("ver")).isEqualTo(2);
        assertThat(claims.getIssuer()).isEqualTo("issuer");
        assertThat(claims.getAudience()).contains("aud");
    }
}