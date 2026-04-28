package com.nttdata.banking.ledger.application.port;

import com.nttdata.banking.ledger.application.dto.AccountRequest;
import com.nttdata.banking.ledger.application.dto.AccountResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AccountService {
    Mono<AccountResponse> create(AccountRequest request);
    Mono<AccountResponse> findById(Long id);
    Flux<AccountResponse> findAll();
    Mono<AccountResponse> update(Long id, AccountRequest request);
    Mono<Void> delete(Long id);
}
