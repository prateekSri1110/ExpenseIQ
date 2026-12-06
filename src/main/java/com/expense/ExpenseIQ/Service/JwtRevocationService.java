package com.expense.ExpenseIQ.Service;

import com.expense.ExpenseIQ.Entity.RevokedJwtToken;
import com.expense.ExpenseIQ.Repository.RevokedJwtTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtRevocationService {

    private final JwtService jwtService;
    private final RevokedJwtTokenRepository revokedJwtTokenRepository;

    public boolean isRevoked(String tokenId) {
        return revokedJwtTokenRepository.existsByTokenId(tokenId);
    }

    @Transactional
    public void revoke(String token) {
        String tokenId = jwtService.extractTokenId(token);
        if (tokenId == null || tokenId.isBlank()) {
            throw new IllegalArgumentException("The JWT does not contain a token ID.");
        }
        if (!revokedJwtTokenRepository.existsByTokenId(tokenId)) {
            revokedJwtTokenRepository.save(new RevokedJwtToken(tokenId, jwtService.extractExpiration(token)));
        }
    }

    @Scheduled(fixedDelayString = "${app.jwt.revocation-cleanup-interval-ms:3600000}")
    @Transactional
    public void removeExpiredRevocations() {
        revokedJwtTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }
}
