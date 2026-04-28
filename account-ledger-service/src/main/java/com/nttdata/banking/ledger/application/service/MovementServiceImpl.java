package com.nttdata.banking.ledger.application.service;

import com.nttdata.banking.ledger.application.dto.MovementRequest;
import com.nttdata.banking.ledger.application.dto.MovementResponse;
import com.nttdata.banking.ledger.application.port.MovementService;
import com.nttdata.banking.ledger.domain.exception.AccountNotFoundException;
import com.nttdata.banking.ledger.domain.exception.InsufficientFundsException;
import com.nttdata.banking.ledger.domain.exception.MovementNotFoundException;
import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.model.Movement;
import com.nttdata.banking.ledger.domain.model.MovementType;
import com.nttdata.banking.ledger.domain.repository.AccountRepository;
import com.nttdata.banking.ledger.domain.repository.IdempotencyKeyRepository;
import com.nttdata.banking.ledger.domain.repository.MovementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.banking.ledger.infrastructure.mapper.MovementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;
    private final MovementMapper movementMapper;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Mono<MovementResponse> register(MovementRequest request, String idempotencyKey) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));

            if (idempotencyKey != null) {
                var existing = idempotencyKeyRepository.findByKey(idempotencyKey);
                if (existing.isPresent()) {
                    log.info("Idempotent request detected for key={}", idempotencyKey);
                    try {
                        return objectMapper.readValue(existing.get().getResponseBody(), MovementResponse.class);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to deserialize cached response", e);
                    }
                }
            }

            Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new AccountNotFoundException(request.getAccountId()));

            MovementType type = MovementType.valueOf(request.getMovementType().name());
            BigDecimal requestValue = request.getValue();
            BigDecimal newBalance;

            if (type == MovementType.DEBIT) {
                if (account.getAvailableBalance().compareTo(requestValue) < 0) {
                    throw new InsufficientFundsException();
                }
                newBalance = account.getAvailableBalance().subtract(requestValue);
            } else {
                newBalance = account.getAvailableBalance().add(requestValue);
            }

            account.setAvailableBalance(newBalance);
            accountRepository.save(account);

            Movement movement = Movement.builder()
                .date(LocalDateTime.now())
                .movementType(type)
                .value(requestValue)
                .balance(newBalance)
                .accountId(account.getId())
                .build();

            Movement saved = movementRepository.save(movement);
            MovementResponse response = movementMapper.toResponse(saved);

            if (idempotencyKey != null) {
                try {
                    idempotencyKeyRepository.save(idempotencyKey, objectMapper.writeValueAsString(response));
                } catch (Exception e) {
                    log.warn("Failed to persist idempotency key={}", idempotencyKey, e);
                }
            }

            log.info("Movement registered: type={}, value={}, accountId={}, newBalance={}",
                type, request.getValue(), account.getId(), newBalance);

            return response;
        }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    public Mono<MovementResponse> findById(Long id) {
        return Mono.fromCallable(() ->
            movementRepository.findById(id)
                .map(movementMapper::toResponse)
                .orElseThrow(() -> new MovementNotFoundException(id))
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<MovementResponse> findAll() {
        return Mono.fromCallable(movementRepository::findAll)
            .subscribeOn(Schedulers.boundedElastic())
            .flatMapIterable(list -> list)
            .map(movementMapper::toResponse);
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.deferContextual(ctx -> Mono.<Void>fromRunnable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            movementRepository.findById(id)
                .orElseThrow(() -> new MovementNotFoundException(id));
            movementRepository.deactivate(id);
            log.info("Movement deactivated with id={}", id);
        }).subscribeOn(Schedulers.boundedElastic()));
    }
}
