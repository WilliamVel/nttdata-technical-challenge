package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovementJpaRepository extends JpaRepository<Movement, Long> {
    List<Movement> findByActiveTrue();
    Optional<Movement> findByIdAndActiveTrue(Long id);
    List<Movement> findByAccountIdAndDateBetweenAndActiveTrue(Long accountId, LocalDateTime start, LocalDateTime end);
}
