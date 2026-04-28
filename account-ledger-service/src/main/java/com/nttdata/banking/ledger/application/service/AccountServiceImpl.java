package com.nttdata.banking.ledger.application.service;

import com.nttdata.banking.ledger.application.dto.AccountRequest;
import com.nttdata.banking.ledger.application.dto.AccountResponse;
import com.nttdata.banking.ledger.application.port.AccountService;
import com.nttdata.banking.ledger.domain.exception.AccountNotFoundException;
import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.repository.AccountRepository;
import com.nttdata.banking.ledger.infrastructure.mapper.AccountMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public Mono<AccountResponse> create(AccountRequest request) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            Account account = accountMapper.toEntity(request);
            account.setAvailableBalance(request.getInitialBalance());
            Account saved = accountRepository.save(account);
            log.info("Account created with id={}", saved.getId());
            return accountMapper.toResponse(saved);
        }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    public Mono<AccountResponse> findById(Long id) {
        return Mono.fromCallable(() ->
            accountRepository.findById(id)
                .map(accountMapper::toResponse)
                .orElseThrow(() -> new AccountNotFoundException(id))
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<AccountResponse> findAll() {
        return Mono.fromCallable(accountRepository::findAll)
            .subscribeOn(Schedulers.boundedElastic())
            .flatMapIterable(list -> list)
            .map(accountMapper::toResponse);
    }

    @Override
    @Transactional
    public Mono<AccountResponse> update(Long id, AccountRequest request) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
            accountMapper.updateEntity(request, existing);
            Account saved = accountRepository.save(existing);
            log.info("Account updated with id={}", saved.getId());
            return accountMapper.toResponse(saved);
        }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.deferContextual(ctx -> Mono.<Void>fromRunnable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
            accountRepository.deleteById(id);
            log.info("Account deleted with id={}", id);
        }).subscribeOn(Schedulers.boundedElastic()));
    }
}
