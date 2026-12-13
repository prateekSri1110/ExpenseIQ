package com.expense.ExpenseIQ.Service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Profile("!test & !upstash")
public class InMemoryJwtTokenStore implements JwtTokenStore {

    private final ConcurrentHashMap<String, Instant> activeTokens = new ConcurrentHashMap<>();

    @Override
    public void store(String tokenId, long ttlSeconds) {
        activeTokens.put(tokenId, Instant.now().plusSeconds(ttlSeconds));
    }

    @Override
    public boolean contains(String tokenId) {
        Instant expiry = activeTokens.get(tokenId);
        if (expiry == null) {
            return false;
        }
        if (expiry.isAfter(Instant.now())) {
            return true;
        }
        activeTokens.remove(tokenId, expiry);
        return false;
    }

    @Override
    public void delete(String tokenId) {
        activeTokens.remove(tokenId);
    }
}
