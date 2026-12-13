package com.expense.ExpenseIQ.Service;

public interface JwtTokenStore {

    void store(String tokenId, long ttlSeconds);

    boolean contains(String tokenId);

    void delete(String tokenId);
}
