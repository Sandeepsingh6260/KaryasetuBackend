package co.karyasetu.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expiryHours;

    public JwtService(
            @Value("${karyasetu.jwt.secret}") String secret,
            @Value("${karyasetu.jwt.expiry-hours:72}") long expiryHours
    ) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret is missing or empty"
            );
        }

        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);

        if (secretBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 bytes long"
            );
        }

        this.key = Keys.hmacShaKeyFor(secretBytes);
        this.expiryHours = expiryHours;
    }

    public String issue(Long userId, String email, String role) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(
                        now.plus(expiryHours, ChronoUnit.HOURS)
                ))
                .signWith(key)
                .compact();
    }

    /**
     * @return user id, ya null agar token invalid/expired ho.
     */
    public Long parseUserId(String token) {

        try {

            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return Long.valueOf(claims.getSubject());

        } catch (Exception e) {
            return null;
        }
    }
}