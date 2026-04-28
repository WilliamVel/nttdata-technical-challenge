package com.nttdata.banking.party.application.port;

import com.nttdata.banking.party.application.dto.CustomerRequest;
import com.nttdata.banking.party.application.dto.CustomerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerService {
    Mono<CustomerResponse> create(CustomerRequest request);
    Mono<CustomerResponse> findById(Long id);
    Flux<CustomerResponse> findAll();
    Mono<CustomerResponse> update(Long id, CustomerRequest request);
    Mono<Void> delete(Long id);
}
