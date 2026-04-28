package com.nttdata.banking.ledger.infrastructure.persistence;

import com.nttdata.banking.ledger.domain.model.Movement;
import com.nttdata.banking.ledger.domain.repository.MovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovementRepositoryAdapter implements MovementRepository {

    private final MovementJpaRepository jpaRepository;

    @Override
    public Movement save(Movement movement) {
        return jpaRepository.save(movement);
    }

    @Override
    public Optional<Movement> findById(Long id) {
        return jpaRepository.findByIdAndActiveTrue(id);
    }

    @Override
    public List<Movement> findAll() {
        return jpaRepository.findByActiveTrue();
    }

    @Override
    public List<Movement> findByAccountIdAndDateBetween(Long accountId, LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByAccountIdAndDateBetweenAndActiveTrue(accountId, start, end);
    }

    @Override
    public void deactivate(Long id) {
        jpaRepository.findById(id).ifPresent(m -> {
            m.setActive(false);
            jpaRepository.save(m);
        });
    }
}
