
package org.wallet.service.helper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Extract and verify all claims
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Generic claim extractor
    public <T> T extractClaim(
            String token,
            Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    // Extract email / subject
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract user ID safely
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> {
            Object userId = claims.get("userId");

            if (userId instanceof Number) {
                return ((Number) userId).longValue();
            }

            throw new IllegalArgumentException(
                    "Invalid or missing userId claim"
            );
        });
    }

    // Extract username
    public String extractUsername(String token) {
        return extractClaim(
                token,
                claims -> claims.get("username", String.class)
        );
    }

    // Check expiration
    public boolean isTokenExpired(String token) {
        Date expiration = extractClaim(
                token,
                Claims::getExpiration
        );

        return expiration == null || expiration.before(new Date());
    }

    // Validate signature and expiration
    public boolean validateToken(String token) {
        try {
            Claims claims = extractAllClaims(token);

            Date expiration = claims.getExpiration();

            return expiration != null
                    && expiration.after(new Date())
                    && claims.get("userId") instanceof Number;

        } catch (Exception e) {
            return false;
        }
    }
}
