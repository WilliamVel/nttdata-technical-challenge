package com.nttdata.banking.ledger.domain.repository;

import com.nttdata.banking.ledger.domain.model.CustomerCache;

import java.util.Optional;

public interface CustomerCacheRepository {
    CustomerCache save(CustomerCache customerCache);
    Optional<CustomerCache> findByCustomerId(Long customerId);
    void deleteById(Long id);
}
