package com.nttdata.banking.ledger.infrastructure.controller;

import com.nttdata.banking.ledger.application.dto.AccountRequest;
import com.nttdata.banking.ledger.application.dto.AccountResponse;
import com.nttdata.banking.ledger.application.port.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountsApi {

    private final AccountService accountService;

    @Override
    public Mono<ResponseEntity<Flux<AccountResponse>>> getAllAccounts(ServerWebExchange exchange) {
        return Mono.just(ResponseEntity.ok(accountService.findAll()));
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> createAccount(
            Mono<AccountRequest> accountRequest, ServerWebExchange exchange) {
        return accountRequest
            .flatMap(accountService::create)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> getAccountById(Long id, ServerWebExchange exchange) {
        return accountService.findById(id)
            .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> updateAccount(
            Long id, Mono<AccountRequest> accountRequest, ServerWebExchange exchange) {
        return accountRequest
            .flatMap(req -> accountService.update(id, req))
            .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteAccount(Long id, ServerWebExchange exchange) {
        return accountService.delete(id)
            .thenReturn(ResponseEntity.<Void>noContent().build());
    }
}
