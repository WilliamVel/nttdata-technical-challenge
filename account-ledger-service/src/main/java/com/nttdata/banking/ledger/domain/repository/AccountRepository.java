package com.nttdata.banking.ledger.domain.repository;

import com.nttdata.banking.ledger.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    Account save(Account account);
    Optional<Account> findById(Long id);
    List<Account> findAll();
    List<Account> findByCustomerId(Long customerId);
    void deleteById(Long id);
}
