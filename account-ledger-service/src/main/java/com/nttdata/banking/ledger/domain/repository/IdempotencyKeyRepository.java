package com.nttdata.banking.ledger.domain.repository;

import com.nttdata.banking.ledger.domain.model.IdempotencyKey;

import java.util.Optional;

public interface IdempotencyKeyRepository {
    Optional<IdempotencyKey> findByKey(String key);
    void save(String key, String responseBody);
}
