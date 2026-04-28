package com.nttdata.banking.ledger.domain.repository;

import com.nttdata.banking.ledger.domain.model.Movement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovementRepository {
    Movement save(Movement movement);
    Optional<Movement> findById(Long id);
    List<Movement> findAll();
    List<Movement> findByAccountIdAndDateBetween(Long accountId, LocalDateTime start, LocalDateTime end);
    void deactivate(Long id);
}
