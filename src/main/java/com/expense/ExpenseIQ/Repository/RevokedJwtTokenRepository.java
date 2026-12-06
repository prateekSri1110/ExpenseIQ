package com.expense.ExpenseIQ.Repository;

import com.expense.ExpenseIQ.Entity.RevokedJwtToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface RevokedJwtTokenRepository extends JpaRepository<RevokedJwtToken, String> {
    boolean existsByTokenId(String tokenId);
    long deleteByExpiresAtBefore(Instant expirationTime);
}
