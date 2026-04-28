package com.nttdata.banking.party.infrastructure.persistence;

import com.nttdata.banking.party.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<Customer, Long> {
}
