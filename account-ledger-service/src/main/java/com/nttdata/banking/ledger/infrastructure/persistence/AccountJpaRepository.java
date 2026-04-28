package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountJpaRepository extends JpaRepository<Account, Long> {
    List<Account> findByCustomerId(Long customerId);
}
