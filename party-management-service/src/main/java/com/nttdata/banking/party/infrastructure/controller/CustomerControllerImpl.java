package com.nttdata.banking.party.infrastructure.controller;

import com.nttdata.banking.party.application.dto.CustomerRequest;
import com.nttdata.banking.party.application.dto.CustomerResponse;
import com.nttdata.banking.party.application.port.CustomerService;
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
public class CustomerControllerImpl implements CustomersApi {

    private final CustomerService customerService;

    @Override
    public Mono<ResponseEntity<Flux<CustomerResponse>>> getAllCustomers(ServerWebExchange exchange) {
        return Mono.just(ResponseEntity.ok(customerService.findAll()));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> createCustomer(
            Mono<CustomerRequest> customerRequest, ServerWebExchange exchange) {
        return customerRequest
            .flatMap(customerService::create)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> getCustomerById(Long id, ServerWebExchange exchange) {
        return customerService.findById(id)
            .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> updateCustomer(
            Long id, Mono<CustomerRequest> customerRequest, ServerWebExchange exchange) {
        return customerRequest
            .flatMap(req -> customerService.update(id, req))
            .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteCustomer(Long id, ServerWebExchange exchange) {
        return customerService.delete(id)
            .thenReturn(ResponseEntity.<Void>noContent().build());
    }
}
