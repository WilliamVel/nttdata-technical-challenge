package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.CustomerCache;
import com.nttdata.banking.ledger.domain.repository.CustomerCacheRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerCacheRepositoryAdapter implements CustomerCacheRepository {

    private final CustomerCacheJpaRepository jpaRepository;

    @Override
    public CustomerCache save(CustomerCache customerCache) {
        return jpaRepository.save(customerCache);
    }

    @Override
    public Optional<CustomerCache> findByCustomerId(Long customerId) {
        return jpaRepository.findByCustomerId(customerId);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
