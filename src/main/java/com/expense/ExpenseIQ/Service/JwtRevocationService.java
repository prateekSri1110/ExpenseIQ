package com.expense.ExpenseIQ.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtRevocationService {

    private final JwtService jwtService;
    private final JwtTokenStore jwtTokenStore;

    public boolean isActive(String tokenId) {
        return jwtTokenStore.contains(tokenId);
    }

    public void register(String token) {
        String tokenId = jwtService.extractTokenId(token);
        if (tokenId == null || tokenId.isBlank()) {
            throw new IllegalArgumentException("The JWT does not contain a token ID.");
        }
        Duration remaining = Duration.between(Instant.now(), jwtService.extractExpiration(token));
        if (remaining.isNegative() || remaining.isZero()) {
            throw new IllegalArgumentException("Cannot register an expired JWT.");
        }
        long ttlSeconds = remaining.getSeconds() + (remaining.getNano() == 0 ? 0 : 1);
        jwtTokenStore.store(tokenId, ttlSeconds);
    }

    public void revoke(String token) {
        String tokenId = jwtService.extractTokenId(token);
        if (tokenId == null || tokenId.isBlank()) {
            throw new IllegalArgumentException("The JWT does not contain a token ID.");
        }
        jwtTokenStore.delete(tokenId);
    }
}
