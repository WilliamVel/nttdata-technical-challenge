package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.IdempotencyKey;
import com.nttdata.banking.ledger.domain.repository.IdempotencyKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IdempotencyKeyRepositoryAdapter implements IdempotencyKeyRepository {

    private final IdempotencyKeyJpaRepository jpaRepository;

    @Override
    public Optional<IdempotencyKey> findByKey(String key) {
        return jpaRepository.findById(key);
    }

    @Override
    public void save(String key, String responseBody) {
        jpaRepository.save(IdempotencyKey.builder()
            .key(key)
            .responseBody(responseBody)
            .createdAt(LocalDateTime.now())
            .build());
    }
}
