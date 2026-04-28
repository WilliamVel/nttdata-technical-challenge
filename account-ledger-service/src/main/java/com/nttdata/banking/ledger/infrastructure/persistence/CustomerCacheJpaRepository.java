package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.CustomerCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerCacheJpaRepository extends JpaRepository<CustomerCache, Long> {
    Optional<CustomerCache> findByCustomerId(Long customerId);
}
