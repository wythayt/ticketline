package ticketline.infrastructure.security;

import ticketline.infrastructure.config.properties.SecurityProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class JwtTokenizer {

    private final SecurityProperties securityProperties;

    public JwtTokenizer(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public String getAuthToken(String user, List<String> roles) {
        byte[] signingKey = securityProperties.getJwtSecret().getBytes();
        SecretKey key = Keys.hmacShaKeyFor(signingKey);

        String token = Jwts.builder()
            .header().add("typ", securityProperties.getJwtType()).and()
            .issuer(securityProperties.getJwtIssuer())
            .audience().add(securityProperties.getJwtAudience()).and()
            .subject(user)
            .expiration(new Date(System.currentTimeMillis() + securityProperties.getJwtExpirationTime()))
            .claim("rol", roles)
            .signWith(key, Jwts.SIG.HS512)
            .compact();
        return securityProperties.getAuthTokenPrefix() + token;
    }

    // overload
    public String getAuthToken(String user, List<String> roles, int tokenVersion) {
        byte[] signingKey = securityProperties.getJwtSecret().getBytes();
        SecretKey key = Keys.hmacShaKeyFor(signingKey);

        String token = Jwts.builder()
            .header().add("typ", securityProperties.getJwtType()).and()
            .issuer(securityProperties.getJwtIssuer())
            .audience().add(securityProperties.getJwtAudience()).and()
            .subject(user)
            .expiration(new Date(System.currentTimeMillis() + securityProperties.getJwtExpirationTime()))
            .claim("rol", roles)
            .claim("ver", tokenVersion)
            .signWith(key, Jwts.SIG.HS512)
            .compact();
        return securityProperties.getAuthTokenPrefix() + token;
    }

    public Map<String, Object> parse(String tokenOrBearer) {
        String token = stripBearer(tokenOrBearer);
        byte[] signingKey = securityProperties.getJwtSecret().getBytes();
        SecretKey key = Keys.hmacShaKeyFor(signingKey);

        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String sign(Map<String, Object> claims) {
        byte[] signingKey = securityProperties.getJwtSecret().getBytes();
        SecretKey key = Keys.hmacShaKeyFor(signingKey);

        return Jwts.builder()
            .claims(claims)
            .issuedAt(new Date())
            .signWith(key)
            .compact();
    }

    private static String stripBearer(String value) {
        if (value == null) return null;
        return value.startsWith("Bearer ") ? value.substring(7) : value;
    }

    private static boolean isBase64(String s) {
        return s != null && s.matches("^[A-Za-z0-9+/=]+$") && s.length() >= 40;
    }
}
