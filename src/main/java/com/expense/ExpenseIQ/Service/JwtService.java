package com.expense.ExpenseIQ.Service;

import com.expense.ExpenseIQ.Config.AuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtService(AuthProperties authProperties) {
        String secret = authProperties.getSecret();
        long expirationMillis = authProperties.getExpirationMs();
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("app.jwt.secret must be a Base64-encoded key of at least 256 bits.", exception);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be a Base64-encoded key of at least 256 bits.");
        }
        if (expirationMillis <= 0) {
            throw new IllegalStateException("app.jwt.expiration-ms must be greater than zero.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationSeconds = expirationMillis / 1000;
        if (expirationSeconds == 0) {
            throw new IllegalStateException("app.jwt.expiration-ms must be at least 1000.");
        }
    }

    public String generateToken(UserDetails userDetails, String name) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userDetails.getUsername())
                .claim("email", userDetails.getUsername())
                .claim("name", name)
                .claim("csrf", UUID.randomUUID().toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plusSeconds(expirationSeconds)))
                .signWith(signingKey)
                .compact();
    }

    public String extractSubject(String token) {
        return claims(token).getSubject();
    }

    public String extractEmail(String token) {
        return claims(token).get("email", String.class);
    }

    public String extractName(String token) {
        return claims(token).get("name", String.class);
    }

    public String extractCsrfToken(String token) {
        return claims(token).get("csrf", String.class);
    }

    public String extractTokenId(String token) {
        return claims(token).getId();
    }

    public Instant extractExpiration(String token) {
        return claims(token).getExpiration().toInstant();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return userDetails.getUsername().equals(extractSubject(token));
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private Claims claims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
